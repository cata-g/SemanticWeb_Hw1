package ro.university.semanticweb.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import ro.university.semanticweb.model.AppUser;
import ro.university.semanticweb.model.Recipe;

import javax.xml.XMLConstants;
import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.transform.OutputKeys;
import javax.xml.transform.Transformer;
import javax.xml.transform.TransformerFactory;
import javax.xml.transform.dom.DOMSource;
import javax.xml.transform.stream.StreamResult;
import javax.xml.transform.stream.StreamSource;
import javax.xml.xpath.XPath;
import javax.xml.xpath.XPathConstants;
import javax.xml.xpath.XPathFactory;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.StringWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class XmlRecipeService {

    private final Path dataFile;
    private final Path xslFile;
    private final XPath xpath = XPathFactory.newInstance().newXPath();
    private Document document;

    public XmlRecipeService(
            @Value("${app.data.file}") String dataFile,
            @Value("${app.xsl.file}") String xslFile
    ) throws Exception {
        this.dataFile = resolveDataFile(dataFile);
        this.xslFile = resolveProjectFile(xslFile);
        ensureDataFileExists();
        reload();
    }

    public synchronized void reload() throws Exception {
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        DocumentBuilder builder = factory.newDocumentBuilder();
        document = builder.parse(dataFile.toFile());
        document.getDocumentElement().normalize();
    }

    public synchronized List<Recipe> findAllRecipes() throws Exception {
        return recipesFromNodes((NodeList) xpath.evaluate("/recipeApplication/recipes/recipe", document, XPathConstants.NODESET));
    }

    public synchronized List<AppUser> findAllUsers() throws Exception {
        NodeList nodes = (NodeList) xpath.evaluate("/recipeApplication/users/user", document, XPathConstants.NODESET);
        List<AppUser> users = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            users.add(userFromNode((Element) nodes.item(i)));
        }
        return users;
    }

    public synchronized AppUser firstUser() throws Exception {
        Node node = (Node) xpath.evaluate("/recipeApplication/users/user[1]", document, XPathConstants.NODE);
        return node == null ? null : userFromNode((Element) node);
    }

    public synchronized AppUser findUserById(String userId) throws Exception {
        String expression = "/recipeApplication/users/user[@id='" + escapeXPathLiteral(userId) + "']";
        Node node = (Node) xpath.evaluate(expression, document, XPathConstants.NODE);
        return node == null ? firstUser() : userFromNode((Element) node);
    }

    public synchronized Recipe findRecipeById(String recipeId) throws Exception {
        String expression = "/recipeApplication/recipes/recipe[@id='" + escapeXPathLiteral(recipeId) + "']";
        Node node = (Node) xpath.evaluate(expression, document, XPathConstants.NODE);
        return node == null ? null : recipeFromNode((Element) node);
    }

    public synchronized List<Recipe> recommendByFirstUserSkill() throws Exception {
        return recommendByUserSkill(null);
    }

    public synchronized List<Recipe> recommendByUserSkill(String userId) throws Exception {
        AppUser user = userId == null || userId.isBlank() ? firstUser() : findUserById(userId);
        if (user == null) {
            return List.of();
        }
        String expression = "/recipeApplication/recipes/recipe[difficulty='" + escapeXPathLiteral(user.getCookingSkill()) + "']";
        return recipesFromNodes((NodeList) xpath.evaluate(expression, document, XPathConstants.NODESET));
    }

    public synchronized List<Recipe> recommendByFirstUserSkillAndCuisine() throws Exception {
        return recommendByUserSkillAndCuisine(null);
    }

    public synchronized List<Recipe> recommendByUserSkillAndCuisine(String userId) throws Exception {
        AppUser user = userId == null || userId.isBlank() ? firstUser() : findUserById(userId);
        if (user == null) {
            return List.of();
        }
        String expression = "/recipeApplication/recipes/recipe[difficulty='" + escapeXPathLiteral(user.getCookingSkill())
                + "' and cuisines/cuisine='" + escapeXPathLiteral(user.getPreferredCuisine()) + "']";
        return recipesFromNodes((NodeList) xpath.evaluate(expression, document, XPathConstants.NODESET));
    }

    public synchronized List<Recipe> findByCuisine(String cuisine) throws Exception {
        String expression = "/recipeApplication/recipes/recipe[cuisines/cuisine='" + escapeXPathLiteral(cuisine) + "']";
        return recipesFromNodes((NodeList) xpath.evaluate(expression, document, XPathConstants.NODESET));
    }

    public synchronized Set<String> cuisineOptions() throws Exception {
        NodeList nodes = (NodeList) xpath.evaluate("/recipeApplication/recipes/recipe/cuisines/cuisine", document, XPathConstants.NODESET);
        Set<String> cuisines = new LinkedHashSet<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            cuisines.add(nodes.item(i).getTextContent());
        }
        return cuisines;
    }

    public synchronized void addRecipe(Recipe recipe) throws Exception {
        recipe.setId(nextId("r", "/recipeApplication/recipes/recipe"));

        Element recipes = (Element) xpath.evaluate("/recipeApplication/recipes", document, XPathConstants.NODE);
        Element recipeElement = document.createElement("recipe");
        recipeElement.setAttribute("id", recipe.getId());
        appendText(recipeElement, "title", recipe.getTitle());

        Element cuisines = document.createElement("cuisines");
        appendText(cuisines, "cuisine", recipe.getCuisineOne());
        appendText(cuisines, "cuisine", recipe.getCuisineTwo());
        recipeElement.appendChild(cuisines);

        appendText(recipeElement, "difficulty", recipe.getDifficulty());
        recipes.appendChild(recipeElement);
        save();
    }

    public synchronized void addUser(AppUser user) throws Exception {
        user.setId(nextId("u", "/recipeApplication/users/user"));

        Element users = (Element) xpath.evaluate("/recipeApplication/users", document, XPathConstants.NODE);
        Element userElement = document.createElement("user");
        userElement.setAttribute("id", user.getId());
        appendText(userElement, "name", user.getName());
        appendText(userElement, "surname", user.getSurname());
        appendText(userElement, "cookingSkill", user.getCookingSkill());
        appendText(userElement, "preferredCuisine", user.getPreferredCuisine());
        users.appendChild(userElement);
        save();
    }

    public synchronized String transformRecipesToHtml(String selectedUserId) throws Exception {
        return transformRecipesToHtml(selectedUserId, null);
    }

    public synchronized String transformRecipesToHtml(String selectedUserId, String selectedCuisine) throws Exception {
        AppUser user = selectedUserId == null || selectedUserId.isBlank() ? firstUser() : findUserById(selectedUserId);
        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        Transformer transformer = factory.newTransformer(new StreamSource(xslFile.toFile()));
        transformer.setParameter("userSkill", user == null ? "" : user.getCookingSkill());
        transformer.setParameter("selectedCuisine", selectedCuisine == null ? "" : selectedCuisine);

        StringWriter writer = new StringWriter();
        transformer.transform(new DOMSource(document), new StreamResult(writer));
        return writer.toString();
    }

    private void ensureDataFileExists() throws IOException {
        if (Files.exists(dataFile)) {
            return;
        }
        Files.createDirectories(dataFile.getParent());
        Path seedFile = resolveProjectFile("src/main/resources/data/recipes.xml");
        Files.copy(seedFile, dataFile);
    }

    private Path resolveDataFile(String configuredPath) {
        Path path = Path.of(configuredPath);
        if (path.isAbsolute() || Files.exists(path)) {
            return path;
        }

        Path projectFolderPath = Path.of("HW_1").resolve(configuredPath);
        if (Files.exists(projectFolderPath) || Files.exists(Path.of("HW_1", "pom.xml"))) {
            return projectFolderPath;
        }

        return path;
    }

    private Path resolveProjectFile(String configuredPath) {
        Path path = Path.of(configuredPath);
        if (path.isAbsolute() || Files.exists(path)) {
            return path;
        }

        Path projectFolderPath = Path.of("HW_1").resolve(configuredPath);
        if (Files.exists(projectFolderPath)) {
            return projectFolderPath;
        }

        return path;
    }

    private void save() throws Exception {
        TransformerFactory factory = TransformerFactory.newInstance();
        factory.setFeature(XMLConstants.FEATURE_SECURE_PROCESSING, true);
        Transformer transformer = factory.newTransformer();
        transformer.setOutputProperty(OutputKeys.INDENT, "yes");
        transformer.setOutputProperty(OutputKeys.ENCODING, "UTF-8");
        transformer.setOutputProperty("{http://xml.apache.org/xslt}indent-amount", "2");

        ByteArrayOutputStream output = new ByteArrayOutputStream();
        transformer.transform(new DOMSource(document), new StreamResult(output));
        Files.writeString(dataFile, output.toString(StandardCharsets.UTF_8), StandardCharsets.UTF_8);
        reload();
    }

    private String nextId(String prefix, String expression) throws Exception {
        NodeList nodes = (NodeList) xpath.evaluate(expression, document, XPathConstants.NODESET);
        int max = 0;
        for (int i = 0; i < nodes.getLength(); i++) {
            Element element = (Element) nodes.item(i);
            String id = element.getAttribute("id").replace(prefix, "");
            try {
                max = Math.max(max, Integer.parseInt(id));
            } catch (NumberFormatException ignored) {
                max = Math.max(max, i + 1);
            }
        }
        return prefix + (max + 1);
    }

    private void appendText(Element parent, String name, String value) {
        Element child = document.createElement(name);
        child.setTextContent(value == null ? "" : value.trim());
        parent.appendChild(child);
    }

    private List<Recipe> recipesFromNodes(NodeList nodes) {
        List<Recipe> recipes = new ArrayList<>();
        for (int i = 0; i < nodes.getLength(); i++) {
            recipes.add(recipeFromNode((Element) nodes.item(i)));
        }
        return recipes;
    }

    private Recipe recipeFromNode(Element element) {
        NodeList cuisines = element.getElementsByTagName("cuisine");
        return new Recipe(
                element.getAttribute("id"),
                text(element, "title"),
                cuisines.getLength() > 0 ? cuisines.item(0).getTextContent() : "",
                cuisines.getLength() > 1 ? cuisines.item(1).getTextContent() : "",
                text(element, "difficulty")
        );
    }

    private AppUser userFromNode(Element element) {
        return new AppUser(
                element.getAttribute("id"),
                text(element, "name"),
                text(element, "surname"),
                text(element, "cookingSkill"),
                text(element, "preferredCuisine")
        );
    }

    private String text(Element element, String tagName) {
        NodeList nodes = element.getElementsByTagName(tagName);
        return nodes.getLength() == 0 ? "" : nodes.item(0).getTextContent();
    }

    private String escapeXPathLiteral(String value) {
        return value == null ? "" : value.replace("'", "&apos;");
    }
}


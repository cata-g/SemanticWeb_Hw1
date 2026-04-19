# Recipe Recommender

A Java Spring Boot web application for recommending recipes using XML, XSD, DTD, XSL and XPath.

## Team Members

- cata-g - solo project

## Contributions

- cata-g: implemented the Spring Boot application, XML data model, XSD/DTD validation files, XPath-based filtering and recommendation logic, XSL table rendering, Thymeleaf pages, Bootstrap styling, and local XML persistence.

## Public GitHub Repository

Repository link: TODO - add the public GitHub repository URL after creating it.

## How to Run

Requirements:

- Java 17 or newer
- Maven

Run from the project folder:

```bash
mvn spring-boot:run
```

Open:

```text
http://localhost:8080/
```

## Features

- Loads recipes and users from a local XML file.
- Displays recipes using XSL.
- Adds recipes and users through forms.
- Saves new data back to the XML file.
- Recommends recipes by selected user's cooking skill.
- Recommends recipes by selected user's cooking skill and preferred cuisine.
- Filters the main recipe table by cuisine.
- Shows recipe details using XPath.

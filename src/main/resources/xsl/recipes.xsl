<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
  <xsl:output method="html" encoding="UTF-8" omit-xml-declaration="yes"/>
  <xsl:param name="userSkill"/>
  <xsl:param name="selectedCuisine"/>

  <xsl:template match="/">
    <table class="table table-sm align-middle mb-0 recipe-table">
      <thead>
      <tr>
        <th>Title</th>
        <th>Cuisine types</th>
        <th>Difficulty</th>
        <th>Details</th>
      </tr>
      </thead>
      <tbody>
      <xsl:for-each select="recipeApplication/recipes/recipe[$selectedCuisine = '' or cuisines/cuisine = $selectedCuisine]">
        <tr>
          <xsl:attribute name="class">
            <xsl:choose>
              <xsl:when test="difficulty = $userSkill">match-row</xsl:when>
              <xsl:otherwise>other-row</xsl:otherwise>
            </xsl:choose>
          </xsl:attribute>
          <td><xsl:value-of select="title"/></td>
          <td>
            <xsl:value-of select="cuisines/cuisine[1]"/>
            <xsl:text>, </xsl:text>
            <xsl:value-of select="cuisines/cuisine[2]"/>
          </td>
          <td>
            <span>
              <xsl:attribute name="class">difficulty-badge difficulty-<xsl:value-of select="difficulty"/></xsl:attribute>
              <xsl:value-of select="difficulty"/>
            </span>
          </td>
          <td>
            <a>
              <xsl:attribute name="href">/recipes/<xsl:value-of select="@id"/></xsl:attribute>
              Open
            </a>
          </td>
        </tr>
      </xsl:for-each>
      </tbody>
    </table>
  </xsl:template>
</xsl:stylesheet>

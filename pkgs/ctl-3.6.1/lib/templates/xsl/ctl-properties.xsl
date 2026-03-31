<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0" xmlns:xsl="http://www.w3.org/1999/XSL/Transform">
<xsl:output method="text"/>

<xsl:variable name="entityName" select="/viewdoc/view/entities/entity/@name"/>
<xsl:variable name="entityType" select="/viewdoc/view/entities/entity/@class"/>
<xsl:variable name="resPrefix" select="concat($entityType, '.', $entityName, '.')"/>

<!--**************************************************************************
    ** "/" template
    ***********************************************************************-->

<xsl:template match="/">
<xsl:apply-templates select="viewdoc"/>
</xsl:template>

<!--**************************************************************************
    ** "viewdoc" template
    ***********************************************************************-->

<xsl:template match="viewdoc">viewdoc.author=<xsl:value-of select="@author"/>
viewdoc.create-date=<xsl:value-of select="@create-date"/>
viewdoc.name=<xsl:value-of select="@name"/>
viewdoc.server=<xsl:value-of select="@server" />
entity.depot=<xsl:value-of select="@project"/>
entity.name=<xsl:value-of select="/viewdoc/entities/entity[@role='target']/@name"/>
entity.classname=<xsl:value-of select="substring-after(/viewdoc/entities/entity[@role='target']/@class,'#')"/>
entity.mapref-uri=<xsl:value-of select="/viewdoc/entities/entity[@role='target']/@mapref-uri"/>
entity.description=<xsl:value-of select="/viewdoc/entities/entity[@role='target']/doc"/>
<xsl:apply-templates select="entities"/>
</xsl:template>

<!--**************************************************************************
    ** "entities" template
    ***********************************************************************-->
<xsl:template match="entities">
<xsl:apply-templates select="entity"/>
</xsl:template>

<!--**************************************************************************
    ** "entity" template
    ***********************************************************************-->
<xsl:template match="entity">
<xsl:apply-templates select="referer"/>
<xsl:apply-templates select="resources"/>
<xsl:apply-templates select="setting"/>
<xsl:apply-templates select="command"/>
<xsl:apply-templates select="statistic"/>
</xsl:template> 


<!--**************************************************************************
    ** "referer" template
    ***********************************************************************-->
<xsl:template match="referer">
referer.name=<xsl:value-of select="$entityName"/>
referer.type=<xsl:value-of select="$entityType"/>
referer.mapref-uri=<xsl:value-of select="@mapref-uri"/>
</xsl:template>

<!--**************************************************************************
    ** "resources" template
    ***********************************************************************-->
<xsl:template match="resources">

<xsl:apply-templates select="assembly"/>
<xsl:apply-templates select="setting"/>
<xsl:apply-templates select="command"/>
<xsl:apply-templates select="statistic"/>
</xsl:template>

<!--**************************************************************************
    ** "assembly" template
    ***********************************************************************-->
<xsl:template match="assembly">
assembly.<xsl:value-of select="name"/>.revision=<xsl:value-of select="@revision"/>
assembly.<xsl:value-of select="name"/>.doc=<xsl:value-of select="doc"/>
assembly.<xsl:value-of select="name"/>.mapref-uri=<xsl:value-of select="@mapref-uri"/>
assembly.<xsl:value-of select="name"/>.type=<xsl:value-of select="substring-after(@type, '#')"/>
</xsl:template>

<!--**************************************************************************
    ** "setting" template
    ***********************************************************************-->
<xsl:template match="setting">
setting.<xsl:value-of select="name"/>.value=<xsl:value-of select="value"/>
setting.<xsl:value-of select="name"/>.settingType=<xsl:value-of select="type"/>
setting.<xsl:value-of select="name"/>.doc=<xsl:value-of select="doc"/>
setting.<xsl:value-of select="name"/>.mapref-uri=<xsl:value-of select="@mapref-uri"/>
setting.<xsl:value-of select="name"/>.type=<xsl:value-of select="@type"/>
</xsl:template>

<!--**************************************************************************
    ** "command" template
    ***********************************************************************-->
<xsl:template match="command">
command.<xsl:value-of select="name"/>.execution-string=<xsl:value-of
							  select="execution-string"/>
command.<xsl:value-of select="name"/>.controller=<xsl:value-of select="controller"/>
command.<xsl:value-of select="name"/>.doc=<xsl:value-of select="doc"/>
command.<xsl:value-of select="$resPrefix"/><xsl:value-of select="name"/>.mapref-uri=<xsl:value-of select="@mapref-uri"/>
command.<xsl:value-of select="name"/>.type=<xsl:value-of select="@type"/>
</xsl:template>

<!--**************************************************************************
    ** "statistic" template
    ***********************************************************************-->
<xsl:template match="statistic">
statistic.<xsl:value-of select="name"/>.metricType=<xsl:value-of select="type"/>
statistic.<xsl:value-of select="name"/>.doc=<xsl:value-of select="doc"/>
statistic.<xsl:value-of select="name"/>.mapref-uri=<xsl:value-of select="@mapref-uri"/>
statistic.<xsl:value-of select="name"/>.type=<xsl:value-of select="@type"/>
</xsl:template>




</xsl:stylesheet>

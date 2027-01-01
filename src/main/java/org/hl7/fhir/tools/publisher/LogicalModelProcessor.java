package org.hl7.fhir.tools.publisher;

import java.util.List;
import java.util.Map;

import org.apache.commons.lang3.NotImplementedException;
import org.hl7.fhir.definitions.generators.specification.SvgGenerator;
import org.hl7.fhir.definitions.model.Definitions;
import org.hl7.fhir.definitions.model.ImplementationGuideDefn;
import org.hl7.fhir.definitions.model.LogicalModel;
import org.hl7.fhir.definitions.model.ResourceDefn;
import org.hl7.fhir.exceptions.FHIRException;
import org.hl7.fhir.services.conformance.profile.BindingResolution;
import org.hl7.fhir.services.conformance.profile.ProfileKnowledgeProvider;
import org.hl7.fhir.services.conformance.profile.ProfileUtilities;
import org.hl7.fhir.services.context.ContextUtilities;
import org.hl7.fhir.model.extensions.ExtensionUtilities;
import org.hl7.fhir.model.core.Element;
import org.hl7.fhir.model.core.ElementDefinition.ElementDefinitionBindingComponent;
import org.hl7.fhir.model.core.Enumerations.FHIRVersion;
import org.hl7.fhir.model.core.Resource;
import org.hl7.fhir.model.core.StructureDefinition;
import org.hl7.fhir.services.renderers.Renderer.RenderingStatus;
import org.hl7.fhir.services.renderers.StructureDefinitionRenderer;
import org.hl7.fhir.services.renderers.utils.RenderingContext;
import org.hl7.fhir.services.renderers.utils.ResourceWrapper;
import org.hl7.fhir.model.extensions.ExtensionDefinitions;
import org.hl7.fhir.utilities.StandardsStatus;
import org.hl7.fhir.utilities.Utilities;
import org.hl7.fhir.utilities.xhtml.XhtmlComposer;
import org.hl7.fhir.utilities.xhtml.XhtmlNode;

public class LogicalModelProcessor extends BuildToolScriptedPageProcessor implements ProfileKnowledgeProvider {

  StructureDefinition definition;
  String tx;
  String dict;
  private Map<String, String> examples;
  private List<LogicalModel> logicalModelSet;
  private ImplementationGuideDefn guide;
  private Definitions definitions;
  private FHIRVersion version;
  private RenderingContext rc;
  
  public LogicalModelProcessor(String title, PageProcessor page, ImplementationGuideDefn ig, String name, String type, String pagePath, StructureDefinition definition, String tx, String dict, Map<String, String> examples, List<LogicalModel> logicalModelSet, Definitions definitions, FHIRVersion version, RenderingContext rc) {
    super(title, ig.getLevel(), page, ig, name, type, pagePath);
    this.guide = ig;
    this.definition = definition;
    this.tx = tx;
    this.dict = dict;
    this.examples = examples;
    this.logicalModelSet = logicalModelSet;
    this.definitions = definitions;
    this.version = version;
    this.rc = rc;
  }

  @Override
  protected String processCommand(String command, String[] com) throws Exception {
    if (com[0].equals("lmheader"))
      return lmHeader(name, definition.getId(), com.length > 1 ? com[1] : null, true);
    else if (com[0].equals("svg"))
      return new SvgGenerator(page, genlevel(), null, true, "", version).generate(definition, com[1], "");        
    else if (com[0].equals("draft-note"))
      return page.getDraftNote(definition);
    else if (com[0].equals("definition"))
      return definition.getDescription();
    else if (com[0].equals("tx"))
      return tx;
    else if (com[0].equals("inv"))
      return genConstraints(definition);
    else if (com[0].equals("resource-table"))
      return genLogicalModelTable(definition, genlevel());
    else if (com[0].equals("dictionary"))
      return dict;
    else if (com[0].equals("lmexamples"))
      return genExampleList();      
    else if (com[0].equals("resref"))
      return "{todo}";      
    else if (com[0].equals("maponthispage"))
      return "{todo}";      
    else if (com[0].equals("mappings"))
      return "{todo}";      
    else if (com[0].equals("fmm-style")) {
      String fmm = ExtensionUtilities.readStringExtension(definition, ExtensionDefinitions.EXT_FMM_LEVEL);
      StandardsStatus ss = ExtensionUtilities.getStandardsStatus(definition);
      if (StandardsStatus.EXTERNAL == ss)
        return "colse";
      else
        return "colsi";
    } else if (com[0].equals("fmm")) {
      String fmm = ExtensionUtilities.readStringExtension(definition, ExtensionDefinitions.EXT_FMM_LEVEL);
      StandardsStatus ss = ExtensionUtilities.getStandardsStatus(definition);
      if (StandardsStatus.EXTERNAL == ss)
        return getFmmFromlevel("", "N/A");
      else
        return getFmmFromlevel("", fmm);
    } else if (com[0].equals("wg")) {
      String wg = ExtensionUtilities.readStringExtension(definition, ExtensionDefinitions.EXT_WORKGROUP);
      return (wg == null || !definitions.getWorkgroups().containsKey(wg) ?  "(No assigned work group)" : "<a _target=\"blank\" href=\""+definitions.getWorkgroups().get(wg).getUrl()+"\">"+definitions.getWorkgroups().get(wg).getName()+"</a> Work Group");
    } else if (com[0].equals("fmm-style"))  {
      String fmm = ExtensionUtilities.readStringExtension(definition, ExtensionDefinitions.EXT_FMM_LEVEL);
      StandardsStatus ss = ExtensionUtilities.getStandardsStatus(definition);
      if (StandardsStatus.EXTERNAL == ss)
        return "colse";
      else
        return "colsi";
    } else if (com[0].equals("wgt")) {
      String fmm = ExtensionUtilities.readStringExtension(definition, ExtensionDefinitions.EXT_FMM_LEVEL);
      StandardsStatus ss = ExtensionUtilities.getStandardsStatus(definition);
      if (StandardsStatus.EXTERNAL == ss)
        return getFmmFromlevel("", "N/A");
      else
        return getFmmFromlevel("", fmm);
    } else 
      return super.processCommand(command, com);
  }
  
  private String getFmmFromlevel(String prefix, String level) throws Exception {
    return "&nbsp;<a href=\""+prefix+"versions.html#maturity\" title=\"Maturity Level\">Maturity Level</a>: "+(Utilities.noString(level) ? "0" : level);
  }


  private String genExampleList() {
    StringBuilder b = new StringBuilder();
    b.append("<table class=\"list\">\r\n");
    for (String n : examples.keySet()) {
      b.append("<tr><td>"+examples.get(n)+"</td><td><a href=\""+n+".xml.html\">XML</a></td><td><a href=\""+n+".json.html\">JSON</a></td></tr>\r\n");
    }
    b.append("</table>\r\n");
    return b.toString();
  }

  private String lmHeader(String n, String title, String mode, boolean hasXMlJson) throws Exception {
    StringBuilder b = new StringBuilder();
    n = n.toLowerCase();

    b.append("<ul class=\"nav nav-tabs\">");
    
    b.append(makeHeaderTab("Content", n+".html", mode==null || "content".equals(mode)));
    b.append(makeHeaderTab("Detailed Descriptions", n+"-definitions.html", "definitions".equals(mode)));
    b.append(makeHeaderTab("Mappings", n+"-mappings.html", "mappings".equals(mode)));
    if (hasXMlJson) {
      b.append(makeHeaderTab("XML", n+".xml.html", "xml".equals(mode)));
      b.append(makeHeaderTab("JSON", n+".json.html", "json".equals(mode)));
    }
    b.append("</ul>\r\n");

    return b.toString();   
  }

  private String genLogicalModelTable(StructureDefinition sd, String prefix) throws Exception {
    ProfileUtilities pu = KindlingUtilities.profileUtilities(page.getWorkerContext(), null, this);
    StructureDefinitionRenderer sdr = new StructureDefinitionRenderer(rc);
    XhtmlNode x = sdr.generateTable(new RenderingStatus(), sd.getId()+"-definitions.html", sd, sd.hasSnapshot() ? false : true, page.getFolders().dstDir, false, sd.getId(), true, prefix, prefix, true, false, null, false, rc, "",
        ResourceWrapper.forResource(rc.getWorker(), sd), "lm");
    return new XhtmlComposer(XhtmlComposer.HTML).compose(x);
  }

  @Override
  protected ResourceDefn getResource() {
    return null;
  }

  @Override
  protected String getDescription() {
    return definition.getDescription();
  }

  // pkp redirection
  @Override
  public boolean isDatatype(String typeSimple) {
    return page.isDatatype(typeSimple);
  }

  @Override
  public boolean isResource(String typeSimple) {
    return page.isResource(typeSimple);  }

  @Override
  public boolean hasLinkFor(String typeSimple) {
    for (LogicalModel lm : logicalModelSet) {
      if (lm.getId().equals(typeSimple))
        return true;
    }
    return page.hasLinkFor(typeSimple);
  }

  @Override
  public String getLinkFor(String corePath, String typeSimple) {
    for (LogicalModel lm : logicalModelSet) {
      if (lm.getId().equals(typeSimple))
        return collapse(corePath, guide.getPrefix()+lm.getId()+".html");
    }
    return page.getLinkFor(corePath, typeSimple);
  }

  private String collapse(String corePath, String link) {
    if (Utilities.noString(corePath))
      return link;
    return corePath+link;
  }

  @Override
  public BindingResolution resolveBinding(StructureDefinition profile, ElementDefinitionBindingComponent binding, String path) throws FHIRException {
    return page.resolveBinding(profile, binding, path);
  }

  public BindingResolution resolveBinding(StructureDefinition profile, String ref, String path, Element context) throws FHIRException {
    return page.resolveBinding(profile, ref, path, context);
  }

  @Override
  public String getLinkForProfile(StructureDefinition profile, String url) {
    return page.getLinkForProfile(profile, url);
  }

  @Override
  public boolean prependLinks() {
    return page.prependLinks();
  }

  @Override
  public String getLinkForUrl(String corePath, String s) {
    // TODO Auto-generated method stub
    return null;
  }

  @Override
  public boolean isPrimitiveType(String typeSimple) {
    throw new NotImplementedException("Not implemented");
  }

  @Override
  public String getCanonicalForDefaultContext() {
    return "http://hl7.org/fhir";
  }

  @Override
  public String getDefinitionsName(Resource resource) {
    return "http://hl7.org/fhir/definitions";
  }
}

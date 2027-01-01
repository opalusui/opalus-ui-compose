import java.nio.file.*;
import java.util.*;
import java.io.*;
import org.jetbrains.kotlin.cli.jvm.compiler.*;
import org.jetbrains.kotlin.config.CompilerConfiguration;
import org.jetbrains.kotlin.com.intellij.openapi.util.Disposer;
import org.jetbrains.kotlin.com.intellij.psi.PsiErrorElement;
import org.jetbrains.kotlin.com.intellij.psi.util.PsiTreeUtil;
import org.jetbrains.kotlin.lexer.KtTokens;
import org.jetbrains.kotlin.psi.*;

class ExtractApi {
    static PrintWriter out;
    static String text(KtElement e) { return e == null ? "" : e.getText(); }
    static void row(String... fields) {
        out.println(String.join("\t", Arrays.stream(fields).map(s -> Base64.getEncoder().encodeToString(s.getBytes(java.nio.charset.StandardCharsets.UTF_8))).toList()));
    }
    static void scan(KtDeclaration d, String owner) {
        if (d.hasModifier(KtTokens.PRIVATE_KEYWORD) || d.hasModifier(KtTokens.INTERNAL_KEYWORD) || d instanceof KtClassInitializer) return;
        String name = d instanceof KtConstructor ? "constructor" : d instanceof KtNamedDeclaration n ? n.getName() : null;
        if (name == null) return;
        String kind = d instanceof KtEnumEntry ? "entry" : d instanceof KtNamedFunction ? "fun" : d instanceof KtProperty ? "property" : "type";
        String sig = d.getText();
        if (d instanceof KtClassOrObject c && c.getBody()!=null) sig=sig.substring(0,c.getBody().getTextRange().getStartOffset()-d.getTextRange().getStartOffset());
        if (d instanceof KtDeclarationWithBody f && f.getBodyExpression()!=null) sig=sig.substring(0,f.getBodyExpression().getTextRange().getStartOffset()-d.getTextRange().getStartOffset()).replaceFirst("=\\s*$", "");
        if (d instanceof KtProperty p && p.getTypeReference()!=null) sig=sig.substring(0,p.getTypeReference().getTextRange().getEndOffset()-d.getTextRange().getStartOffset());
        var doc=d.getDocComment();
        if(doc!=null) sig=sig.replace(doc.getText(),"");
        String receiver=d instanceof KtCallableDeclaration cd ? text(cd.getReceiverTypeReference()) : "";
        row("D", owner, name, kind, receiver, sig.strip(),doc==null?"":doc.getText(),d.getContainingKtFile().getText().substring(0,d.getTextRange().getStartOffset()).lines().count()+1+"");
        var params=d instanceof KtClass c ? c.getPrimaryConstructorParameters() : d instanceof KtCallableDeclaration cd ? cd.getValueParameters() : List.<KtParameter>of();
        for(var p:params) row("P",String.valueOf(p.getName()),text(p.getTypeReference()),text(p.getDefaultValue()),p.getDocComment()==null?"":p.getDocComment().getText());
        if(d instanceof KtClassOrObject c) for(var child:c.getDeclarations()) scan(child,owner.isEmpty()?name:owner+"."+name);
    }
    public static void main(String[] args) throws Exception {
        var disposable=Disposer.newDisposable();
        Files.createDirectories(Path.of("docs/build"));
        try(var writer=new PrintWriter("docs/build/public-api.tsv","UTF-8")) {
            out=writer;
            var config=new CompilerConfiguration();
            org.jetbrains.kotlin.cli.FrontendConfigurationKeysKt.setExtensionsStorage(config,new org.jetbrains.kotlin.compiler.plugin.CompilerPluginRegistrar.ExtensionStorage());
            var env=KotlinCoreEnvironment.createForProduction(disposable,config,EnvironmentConfigFiles.JVM_CONFIG_FILES);
            var factory=new KtPsiFactory(env.getProject(),false);
            for(String module:List.of("opalus-ui-core","opalus-ui-liquid","opalus-ui-adapter-nav3")) {
                try(var paths=Files.walk(Path.of(module,"src/commonMain/kotlin"))) {
                    for(var path:paths.filter(p -> p.toString().endsWith(".kt")).sorted().toList()) {
                        var file=factory.createFile(path.getFileName().toString(),Files.readString(path).replace("\r\n","\n").replace("\uFEFF",""));
                        var error=PsiTreeUtil.findChildOfType(file,PsiErrorElement.class);
                        if(error!=null) throw new IOException(path+": "+error.getErrorDescription());
                        row("F",path.toString().replace('\\','/'),file.getPackageFqName().asString());
                        for(var d:file.getDeclarations()) scan(d,"");
                    }
                }
            }
            if(writer.checkError()) throw new IOException("API output failed");
        } finally { Disposer.dispose(disposable); }
    }
}

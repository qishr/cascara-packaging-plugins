package io.github.qishr.cascara.packaging.shared;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

import org.gradle.api.Project;
import org.gradle.api.file.RegularFileProperty;
import org.gradle.api.plugins.ExtensionContainer;
import org.gradle.api.provider.ListProperty;
import org.gradle.api.provider.Property;
import org.gradle.process.CommandLineArgumentProvider;
import org.gradlex.javamodule.packaging.JavaModulePackagingExtension;

// public final class SharedPackagingSupport {
//     private SharedPackagingSupport() {}

//     public static void configureCommon(Project project, CascaraPackagingExtension ext) {
//         project.getPluginManager().apply("org.gradlex.java-module-packaging");

//         JavaModulePackagingExtension jpkg = project.getExtensions().getByType(JavaModulePackagingExtension.class);

//         ext.getPublisher().convention("qishr.github.io");
//         ext.getFileAssociations().convention(
//             project.getLayout().getProjectDirectory().file("src/main/jpackage/macos/file-assoc.properties")
//         );

//         jpkg.getVendor().convention(ext.getPublisher());
//         jpkg.getJlinkOptions().addAll(
//             "--strip-debug",
//             "--no-header-files",
//             "--no-man-pages",
//             "--ignore-signing-information"
//         );

//         project.afterEvaluate(p -> jpkg.getAddModules().addAll(ext.getModules().getOrElse(List.of())));
//     }
// }

public final class SharedPackagingSupport {
    public static final String EXTENSION_NAME = "cascaraPackaging";

    private SharedPackagingSupport() {}

    public static CascaraPackagingExtension getOrCreateExtension(Project project) {
        ExtensionContainer extensions = project.getExtensions();
        Object existing = extensions.findByName(EXTENSION_NAME);
        if (existing instanceof CascaraPackagingExtension) {
            return (CascaraPackagingExtension) existing;
        }
        return extensions.create(EXTENSION_NAME, CascaraPackagingExtension.class);
    }

    public static CascaraPackagingExtension configureCommon(Project project) {
        CascaraPackagingExtension ext = getOrCreateExtension(project);
        configureCommon(project, ext);
        return ext;
    }

    public static void configureCommon(Project project, CascaraPackagingExtension ext) {
        project.getPluginManager().apply("org.gradlex.java-module-packaging");

        JavaModulePackagingExtension jpkg = project.getExtensions().getByType(JavaModulePackagingExtension.class);

        ext.getPublisher().convention("qishr.github.io");
        ext.getFileAssociations().convention(
            project.getLayout().getProjectDirectory().file("src/main/jpackage/macos/file-assoc.properties")
        );

        jpkg.getVendor().convention(ext.getPublisher());
        jpkg.getJlinkOptions().addAll(
            "--strip-debug",
            "--no-header-files",
            "--no-man-pages",
            "--ignore-signing-information"
        );

        project.afterEvaluate(p -> jpkg.getAddModules().addAll(ext.getModules().getOrElse(List.of())));
    }
}
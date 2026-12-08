package io.github.qishr.cascara.meta.packaging.linux

import groovy.transform.CompileStatic
import io.github.qishr.cascara.packaging.shared.CascaraPackagingExtension
import io.github.qishr.cascara.packaging.shared.SharedPackagingSupport
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradlex.javamodule.packaging.JavaModulePackagingExtension

@CompileStatic
class CascaraLinuxPackagingPlugin implements Plugin<Project> {

    @Override
    void apply(Project project) {
        project.pluginManager.apply 'org.gradlex.java-module-packaging'

        CascaraPackagingExtension sharedExt = SharedPackagingSupport.getOrCreateExtension(project);
        SharedPackagingSupport.configureCommon(project, sharedExt);

        def jpkg = project.extensions.getByType(JavaModulePackagingExtension)
        def linuxExt = project.extensions.create('linuxPackaging', LinuxPackagingExtension)

        linuxExt.icon.convention(
            project.layout.projectDirectory.file('src/main/jpackage/linux/icon.png')
        )
        linuxExt.packageTypes.convention(['app-image'])

        def linuxArgsProvider = project.provider {
            List<String> args = new ArrayList<String>()

            if (sharedExt.fileAssociations.isPresent()) {
                def assoc = sharedExt.fileAssociations.get().asFile
                if (assoc.exists()) {
                    args.addAll('--file-associations', assoc.absolutePath)
                }
            }

            def resolvedIcon = linuxExt.icon.isPresent() ? linuxExt.icon.get().asFile : null
            if (resolvedIcon == null && sharedExt.icon.isPresent()) {
                resolvedIcon = sharedExt.icon.get().asFile
            }
            if (resolvedIcon != null && resolvedIcon.exists()) {
                args.addAll('--icon', resolvedIcon.absolutePath)
            }

            if (sharedExt.copyright.isPresent() && !sharedExt.copyright.get().isBlank()) {
                args.addAll('--copyright', sharedExt.copyright.get())
            }

            return (List<String>) args
        }

        jpkg.targetsWithOs('linux') { target ->
            // target.singleStepPackaging = true
            target.singleStepPackaging.set(true)
            target.packageTypes.set(linuxExt.packageTypes)
            target.options.addAll(linuxArgsProvider)
            target.options.addAll(linuxExt.extraOptions)
        }

        project.afterEvaluate {
            List<String> allModules = new ArrayList<String>()
            allModules.addAll(sharedExt.modules.getOrElse(Collections.emptyList()))
            allModules.addAll(linuxExt.modules.getOrElse(Collections.emptyList()))
            if (!allModules.isEmpty()) {
                jpkg.addModules.addAll(allModules)
            }
        }
    }
}
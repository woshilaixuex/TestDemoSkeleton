package com.elyric.plugin

import com.google.devtools.ksp.processing.CodeGenerator
import com.google.devtools.ksp.processing.Dependencies
import com.google.devtools.ksp.processing.KSPLogger
import com.google.devtools.ksp.processing.Resolver
import com.google.devtools.ksp.processing.SymbolProcessor
import com.google.devtools.ksp.symbol.KSAnnotated
import com.google.devtools.ksp.symbol.KSClassDeclaration
import com.google.devtools.ksp.symbol.KSFile
import com.google.devtools.ksp.symbol.KSType
import com.google.devtools.ksp.validate

class DemoPageProcessor(
    private val codeGenerator: CodeGenerator,
    private val logger: KSPLogger
) : SymbolProcessor {

    private val entries = mutableListOf<PageEntry>()
    private val sourceFiles = mutableSetOf<KSFile>()
    private var generated = false

    override fun process(resolver: Resolver): List<KSAnnotated> {
        val symbols = resolver
            .getSymbolsWithAnnotation(ANNOTATION_FQN)
            .filterIsInstance<KSClassDeclaration>()
            .toList()

        val invalid = symbols.filter { !it.validate() }

        symbols.filter { it.validate() }.forEach { decl ->
            extractEntry(decl)?.let { entries.add(it) }
            decl.containingFile?.let { sourceFiles.add(it) }
        }

        return invalid
    }

    override fun finish() {
        // 所有轮次结束后统一生成一次，避免多轮重复写文件。
        if (generated || entries.isEmpty()) return
        generated = true
        generateRegistry(entries)
    }

    private fun extractEntry(classDecl: KSClassDeclaration): PageEntry? {
        val annotation = classDecl.annotations.firstOrNull {
            it.shortName.asString() == "DemoPage"
        } ?: return null

        val args = annotation.arguments.associate { it.name?.asString() to it.value }

        val path = args["path"] as? String ?: return null
        val title = args["title"] as? String ?: ""
        val description = args["description"] as? String ?: ""
        val type = enumName(args["type"]) ?: "FILE"
        val hostType = resolveHostType(classDecl)
        val className = classDecl.qualifiedName?.asString() ?: return null

        return PageEntry(path, title, description, type, hostType, className)
    }

    /** 从枚举类型的注解参数中取枚举名，如 FOLDER / FILE。 */
    private fun enumName(value: Any?): String? {
        return when (value) {
            is KSType -> value.declaration.simpleName.asString()
            null -> null
            else -> value.toString().substringAfterLast('.')
        }
    }

    /** 向上遍历父类，判断宿主是 Activity 还是 Fragment。 */
    private fun resolveHostType(classDecl: KSClassDeclaration): String {
        var current: KSClassDeclaration? = classDecl
        while (current != null) {
            when (current.qualifiedName?.asString()) {
                "androidx.fragment.app.Fragment" -> return "FRAGMENT"
                "android.app.Activity",
                "androidx.appcompat.app.AppCompatActivity",
                "androidx.activity.ComponentActivity" -> return "ACTIVITY"
            }
            current = current.superTypes
                .mapNotNull { it.resolve().declaration as? KSClassDeclaration }
                .firstOrNull { it.classKind.type == "class" }
        }
        return "FRAGMENT"
    }

    private fun generateRegistry(entries: List<PageEntry>) {
        // 聚合型输出：依赖所有携带 @DemoPage 的源文件，
        // 必须传入 originating files，否则增量编译会误删生成的文件。
        val file = codeGenerator.createNewFile(
            dependencies = Dependencies(aggregating = true, *sourceFiles.toTypedArray()),
            packageName = PACKAGE,
            fileName = "DemoRouteRegistry"
        )
        file.bufferedWriter().use { it.write(buildCode(entries)) }
    }

    private fun buildCode(entries: List<PageEntry>): String {
        val registrations = entries.joinToString("\n") { e ->
            val clazzArg = if (e.type == "FOLDER") "null" else "${e.className}::class.java"
            """
        DemoRouter.addRouter(
            PageNode(
                path = "${e.path.escape()}",
                title = "${e.title.escape()}",
                description = "${e.description.escape()}",
                type = PageType.${e.type},
                hostType = HostType.${e.hostType},
                clazz = $clazzArg
            )
        )""".trimIndent().prependIndent("        ")
        }

        return buildString {
            appendLine("// 自动生成，请勿手动修改")
            appendLine("package $PACKAGE")
            appendLine()
            appendLine("import com.elyric.skeleton.page.HostType")
            appendLine("import com.elyric.skeleton.page.PageNode")
            appendLine("import com.elyric.skeleton.page.PageType")
            appendLine("import com.elyric.skeleton.router.DemoRouter")
            appendLine()
            appendLine("object DemoRouteRegistry {")
            appendLine("    fun init() {")
            append(registrations)
            appendLine()
            appendLine("    }")
            appendLine("}")
        }
    }

    private fun String.escape(): String =
        replace("\\", "\\\\").replace("\"", "\\\"")

    data class PageEntry(
        val path: String,
        val title: String,
        val description: String,
        val type: String,
        val hostType: String,
        val className: String
    )

    companion object {
        private const val ANNOTATION_FQN = "com.elyric.skeleton.annotation.DemoPage"
        private const val PACKAGE = "com.elyric.skeleton.generated"
    }
}

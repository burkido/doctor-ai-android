import com.burkido.convention.addUiLayerDependencies
import org.gradle.api.Plugin
import org.gradle.api.Project
import org.gradle.kotlin.dsl.dependencies

class AndroidFeatureUiConventionPlugin : Plugin<Project> {

    override fun apply(target: Project) {
        target.run {
            pluginManager.apply{
                apply("medicineai.android.library.compose")
                apply("medicineai.hilt")
            }

            dependencies {
                addUiLayerDependencies(target)
            }
        }
    }
}
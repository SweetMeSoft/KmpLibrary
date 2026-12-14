package com.sweetmesoft.kmpbase.base

import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.bottomSheet.BottomSheetNavigator
import com.russhwolf.settings.Settings
import com.sweetmesoft.kmpbase.controls.alerts.PopupHandler
import dev.icerock.moko.permissions.DeniedAlwaysException
import dev.icerock.moko.permissions.DeniedException
import dev.icerock.moko.permissions.Permission
import dev.icerock.moko.permissions.PermissionState
import dev.icerock.moko.permissions.PermissionsController
import dev.icerock.moko.permissions.RequestCanceledException
import dev.icerock.moko.permissions.compose.PermissionsControllerFactory
import kotlin.coroutines.cancellation.CancellationException

open class BaseViewModel : ViewModel() {
    var baseState by mutableStateOf(BaseState())
        internal set

    data class BaseState(
        val drawerState: DrawerState = DrawerState(DrawerValue.Closed)
    )

    companion object {
        lateinit var navigator: Navigator
        lateinit var bottomSheetNavigator: BottomSheetNavigator
        lateinit var controller: PermissionsController
        lateinit var factory: PermissionsControllerFactory

        val isNavigatorInitialized: Boolean
            get() = ::navigator.isInitialized

        val isBottomSheetNavigatorInitialized: Boolean
            get() = ::bottomSheetNavigator.isInitialized

        val isPermissionsControllerInitialized: Boolean
            get() = ::controller.isInitialized

        val isPermissionsFactoryInitialized: Boolean
            get() = ::factory.isInitialized
    }

    val settings = Settings()

    protected suspend fun requestPermission(permission: Permission): Boolean {
        if (!isPermissionsControllerInitialized) {
            throw IllegalStateException(
                "BaseViewModel.controller is not initialized. Bind Moko PermissionsController before calling requestPermission."
            )
        }

        if (controller.isPermissionGranted(permission)) {
            return true
        }

        try {
            controller.providePermission(permission)
        } catch (e: CancellationException) {
            throw e
        } catch (_: DeniedAlwaysException) {
            controller.openAppSettings()
            return false
        } catch (_: DeniedException) {
            return false
        } catch (_: RequestCanceledException) {
            return false
        } catch (e: Exception) {
            PopupHandler.displayAlert(
                title = "Permission Error",
                message = e.message ?: "Failed to request permission $permission."
            )
            return false
        }

        return controller.getPermissionState(permission) == PermissionState.Granted
    }

    fun updateTab(index: Int) {
        BaseDrawerScreen.currentTab.value = index
        BaseDrawerScreen.selectedTab.value = null
    }

    fun updateBottomTab(index: Int) {
        BaseBottomBarScreen.currentTab.value = index
    }

    suspend fun openDrawer() {
        baseState.drawerState.open()
    }

    suspend fun closeDrawer() {
        baseState.drawerState.close()
    }
}

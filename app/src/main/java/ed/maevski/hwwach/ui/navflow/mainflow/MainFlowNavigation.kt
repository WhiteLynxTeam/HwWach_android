package ed.maevski.hwwach.ui.navflow.mainflow

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.repeatOnLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ed.maevski.hwwach.ui.FlowNavigation
import ed.maevski.hwwach.ui.navflow.adminflow.AdminFlowNavigation
import ed.maevski.hwwach.ui.navflow.mainflow.addasset.AddAssetScreen
import ed.maevski.hwwach.ui.navflow.mainflow.addasset.AddAssetScreenEvent
import ed.maevski.hwwach.ui.navflow.mainflow.addasset.AddAssetScreenViewModel
import ed.maevski.hwwach.ui.navflow.mainflow.assetdetail.AssetDetailScreen
import ed.maevski.hwwach.ui.navflow.mainflow.employees.EmployeesScreen
import ed.maevski.hwwach.ui.navflow.mainflow.assignments.AssignmentsScreen
import ed.maevski.hwwach.ui.navflow.mainflow.assignments.AssignmentsViewModel
import ed.maevski.hwwach.ui.navflow.mainflow.assetdetail.AssetDetailScreenEvent
import ed.maevski.hwwach.ui.navflow.mainflow.assetdetail.AssetDetailScreenViewModel
import ed.maevski.hwwach.ui.navflow.mainflow.camera.CameraEvent
import ed.maevski.hwwach.ui.navflow.mainflow.camera.CameraScreen
import ed.maevski.hwwach.ui.navflow.mainflow.camera.CameraViewModel
import ed.maevski.hwwach.ui.navflow.mainflow.changepasswordscreen.ChangePasswordEvent
import ed.maevski.hwwach.ui.navflow.mainflow.changepasswordscreen.ChangePasswordScreen
import ed.maevski.hwwach.ui.navflow.mainflow.changepasswordscreen.ChangePasswordViewModel
import ed.maevski.hwwach.ui.navflow.mainflow.fullimage.FullImageScreen
import ed.maevski.hwwach.ui.navflow.mainflow.fullimage.FullImageScreenEvent
import ed.maevski.hwwach.ui.navflow.mainflow.fullimage.FullImageScreenViewModel
import ed.maevski.hwwach.ui.navflow.mainflow.mainscreen.InnerMainFlowNavigation
import ed.maevski.hwwach.ui.navflow.mainflow.mainscreen.MainScreen
import ed.maevski.hwwach.ui.navflow.mainflow.mainscreen.MainScreenEvent
import ed.maevski.hwwach.ui.navflow.mainflow.mainscreen.MainScreenViewModel


class MainFlowNavigation(
    val navController: NavHostController,
    onFinished: (routeName: String) -> Unit
) : FlowNavigation(onFinished) {
    override val startRoute: String
        get() = Routes.MainScreen.route

    override fun addFlow(builder: NavGraphBuilder) {
        with(builder) {

            // ===== MAIN =====
            composable(Routes.MainScreen.route) {
                val innerMainNavController = rememberNavController()
                val innerMainFlowNavigation = InnerMainFlowNavigation(
                    navController = innerMainNavController,
                    onNavigateToFullImage = { clientId ->
                        navController.navigate("MainFlowNavigator.FullImageScreen/$clientId")
                    },
                    onNavigateToAddAsset = {
                        navController.navigate(Routes.AddAssetScreen.create())
                    },
                    onNavigateToAssetDetail = { clientId ->
                        navController.navigate("MainFlowNavigator.AssetDetailScreen/$clientId")
                    },
                    onNavigateToChangePassword = {
                        navController.navigate("MainFlowNavigator.ChangePasswordScreen")
                    },
                    onNavigateToCamera = {
                        navController.navigate("MainFlowNavigator.CameraScreen")
                    },
                    onNavigateToAdmin = {
                        navController.navigate(AdminFlowNavigation.Routes.AdminHubScreen.route)
                    },
                    onNavigateToEmployees = {
                        navController.navigate(Routes.EmployeesScreen.route) { launchSingleTop = true }
                    },
                    onNavigateToAssignments = {
                        navController.navigate(Routes.AssignmentsScreen.route)
                    },
                    onLogout = {
                        navController.navigate("StartFlowNavigator.AuthScreen") {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onFinished = {}
                )

                val viewModel = hiltViewModel<MainScreenViewModel>()
                val state by viewModel.state.collectAsStateWithLifecycle()

                val lifecycleOwner = LocalLifecycleOwner.current

                LaunchedEffect(viewModel.events, lifecycleOwner.lifecycle) {
                    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        viewModel.events.collect { event ->
                            when (event) {
                                is MainScreenEvent.NavigateToBottomMenuItem -> {
                                    innerMainFlowNavigation.navigateToIndex(event.index)
                                }
                            }
                        }
                    }
                }

                MainScreen(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    onAction = viewModel::handleAction,
                    innerMainFlowNavigation = innerMainFlowNavigation
                )
            }

            // ===== Добавление нового актива в инвентаризацию =====
            composable(
                route = Routes.AddAssetScreen.route,
                arguments = listOf(navArgument("editClientId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) {
                val viewModel = hiltViewModel<AddAssetScreenViewModel>()
                val state by viewModel.state.collectAsStateWithLifecycle()

                val lifecycleOwner = LocalLifecycleOwner.current
                val context = LocalContext.current

                LaunchedEffect(viewModel.events, lifecycleOwner.lifecycle) {
                    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        viewModel.events.collect { event ->
                            when (event) {
                                AddAssetScreenEvent.NavigateBack -> {
                                    navController.popBackStack()
                                }
                                is AddAssetScreenEvent.NavigateToFullImage -> {
                                    navController.navigate("MainFlowNavigator.FullImageScreen/${event.clientId}")
                                }
                                is AddAssetScreenEvent.ShowMessage -> {
                                    android.widget.Toast.makeText(context, event.message, android.widget.Toast.LENGTH_SHORT).show()
                                }
                                is AddAssetScreenEvent.ShowErrorMessage -> {
                                    android.widget.Toast.makeText(context, event.message, android.widget.Toast.LENGTH_LONG).show()
                                }
                                // не ушедший актив из очереди — открыть на правку
                                is AddAssetScreenEvent.NavigateToEdit -> {
                                    navController.navigate(Routes.AddAssetScreen.create(event.clientId))
                                }
                            }
                        }
                    }
                }

                AddAssetScreen(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    onAction = viewModel::handleAction,
                    onNavigateToCamera = {
                        navController.navigate("MainFlowNavigator.CameraScreen")
                    }
                )
            }

            // ===== Полноэкранный показ картинки =====
            composable(
                route = Routes.FullImageScreen.route,
                arguments = listOf(navArgument("clientId") { type = NavType.StringType })
            ) { backStackEntry ->
                val viewModel = hiltViewModel<FullImageScreenViewModel>()
                val state by viewModel.state.collectAsStateWithLifecycle()

                val lifecycleOwner = LocalLifecycleOwner.current

                LaunchedEffect(viewModel.events, lifecycleOwner.lifecycle) {
                    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        viewModel.events.collect { event ->
                            when (event) {
                                is FullImageScreenEvent.NavigateBack -> {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                }

                FullImageScreen(
                    state = state,
                    onAction = viewModel::handleAction,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // ===== Детализация актива (Инвентарная карточка) =====
            composable(
                route = Routes.AssetDetailScreen.route,
                arguments = listOf(navArgument("clientId") { type = NavType.StringType })
            ) { backStackEntry ->
                val viewModel = hiltViewModel<AssetDetailScreenViewModel>()
                val state by viewModel.state.collectAsStateWithLifecycle()

                val lifecycleOwner = LocalLifecycleOwner.current
                val context = LocalContext.current

                LaunchedEffect(viewModel.events, lifecycleOwner.lifecycle) {
                    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        viewModel.events.collect { event ->
                            when (event) {
                                AssetDetailScreenEvent.NavigateBack -> {
                                    navController.popBackStack()
                                }
                                AssetDetailScreenEvent.NavigateToEdit -> {
                                    backStackEntry.arguments?.getString("clientId")?.let { id ->
                                        navController.navigate(Routes.AddAssetScreen.create(id))
                                    }
                                }
                                is AssetDetailScreenEvent.NavigateToFullImage -> {
                                    navController.navigate("MainFlowNavigator.FullImageScreen/${event.clientId}")
                                }
                                AssetDetailScreenEvent.ShowDeleteConfirmation -> {
                                    android.widget.Toast.makeText(context, "Удаление (заглушка)", android.widget.Toast.LENGTH_SHORT).show()
                                }
                                is AssetDetailScreenEvent.ShowErrorMessage -> {
                                    android.widget.Toast.makeText(context, event.message, android.widget.Toast.LENGTH_SHORT).show()
                                }
                            }
                        }
                    }
                }

                AssetDetailScreen(
                    state = state,
                    onAction = viewModel::handleAction,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // ===== Смена пароля из профиля =====
            composable(Routes.ChangePasswordScreen.route) {
                val viewModel = hiltViewModel<ChangePasswordViewModel>()
                val state by viewModel.state.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current

                LaunchedEffect(viewModel.events, lifecycleOwner.lifecycle) {
                    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        viewModel.events.collect { event ->
                            when (event) {
                                ChangePasswordEvent.Exit -> {
                                    navController.popBackStack()
                                }
                            }
                        }
                    }
                }

                ChangePasswordScreen(
                    modifier = Modifier.fillMaxSize(),
                    state = state,
                    onAction = viewModel::handleAction
                )
            }

            // ===== Камера (CameraX) =====
            // ===== МНЕ НАЗНАЧЕНО =====
            composable(Routes.EmployeesScreen.route) {
                EmployeesScreen(onBack = { navController.popBackStack() })
            }

            composable(Routes.AssignmentsScreen.route) {
                val viewModel = hiltViewModel<AssignmentsViewModel>()
                val state by viewModel.state.collectAsStateWithLifecycle()
                AssignmentsScreen(
                    state = state,
                    onAction = viewModel::handleAction,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.CameraScreen.route) {
                val viewModel = hiltViewModel<CameraViewModel>()
                val state by viewModel.state.collectAsStateWithLifecycle()
                val lifecycleOwner = LocalLifecycleOwner.current

                LaunchedEffect(viewModel.events, lifecycleOwner.lifecycle) {
                    lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                        viewModel.events.collect { event ->
                            when (event) {
                                CameraEvent.NavigateBack -> navController.popBackStack()
                            }
                        }
                    }
                }

                CameraScreen(
                    state = state,
                    onAction = viewModel::handleAction,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    sealed class Routes(val route: String) {
        data object MainScreen : Routes(route = "MainFlowNavigator.MainScreen")
        // editClientId — правка существующего актива той же формой
        data object AddAssetScreen : Routes(route = "MainFlowNavigator.AddAssetScreen?editClientId={editClientId}") {
            fun create(editClientId: String? = null): String =
                if (editClientId == null) "MainFlowNavigator.AddAssetScreen" else "MainFlowNavigator.AddAssetScreen?editClientId=$editClientId"
        }
        data object FullImageScreen : Routes(route = "MainFlowNavigator.FullImageScreen/{clientId}")
        data object AssetDetailScreen : Routes(route = "MainFlowNavigator.AssetDetailScreen/{clientId}")
        data object ChangePasswordScreen : Routes(route = "MainFlowNavigator.ChangePasswordScreen")
        data object CameraScreen : Routes(route = "MainFlowNavigator.CameraScreen")
        data object EmployeesScreen : Routes(route = "MainFlowNavigator.EmployeesScreen")
        data object AssignmentsScreen : Routes(route = "MainFlowNavigator.AssignmentsScreen")
    }
}
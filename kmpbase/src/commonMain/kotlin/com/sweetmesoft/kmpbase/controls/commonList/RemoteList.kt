package com.sweetmesoft.kmpbase.controls.commonList

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sweetmesoft.kmpbase.controls.alerts.PopupHandler
import com.sweetmesoft.kmpbase.tools.NetworkException
import com.sweetmesoft.kmpbase.tools.NetworkUtils.get
import com.sweetmesoft.kmpbase.tools.emptyFunction
import dev.seyfarth.tablericons.TablerIcons
import dev.seyfarth.tablericons.outlined.Plus
import kmplibrary.kmpbase.generated.resources.Loading
import kmplibrary.kmpbase.generated.resources.Res
import kotlinx.coroutines.launch
import org.jetbrains.compose.resources.stringResource

@OptIn(ExperimentalMaterial3Api::class)
@Composable
inline fun <reified T : Any> RemoteList(
    modifier: Modifier = Modifier,
    url: String,
    list: List<T> = emptyList(),
    refresh: Boolean = false,
    title: String = "",
    bearer: String = "",
    crossinline itemContent: (@Composable (T) -> Unit),
    crossinline refreshedList: ((List<T>) -> Unit) = {},
    noinline addClick: (() -> Unit) = emptyFunction,
    noinline onError: ((Throwable) -> Unit)? = null
) {
    var isLoading by remember { mutableStateOf(url.isNotBlank()) }
    var isRefreshing by remember { mutableStateOf(false) }
    var hasLoadedOnce by remember(url, bearer) { mutableStateOf(false) }
    var fetchedItems by remember(url, bearer) { mutableStateOf<List<T>?>(null) }
    val scope = rememberCoroutineScope()

    val reportError: suspend (Throwable) -> Unit = { error ->
        if (onError != null) {
            onError(error)
        } else if (error !is NetworkException) {
            PopupHandler.displayAlert(
                title = "Network Error",
                message = error.message ?: "Failed to load list data from $url."
            )
        }
    }

    val refreshAction: () -> Unit = {
        if (url.isNotBlank()) {
            scope.launch {
                isRefreshing = true
                get<List<T>>(url = url, showLoading = false, bearer = bearer)
                    .onSuccess { response ->
                        fetchedItems = response.obj
                        refreshedList(response.obj)
                    }
                    .onFailure { error ->
                        reportError(error)
                    }
                isRefreshing = false
            }
        }
    }

    LaunchedEffect(url, bearer, refresh) {
        if (url.isBlank()) {
            isLoading = false
            return@LaunchedEffect
        }
        if (!hasLoadedOnce || refresh) {
            hasLoadedOnce = true
            isLoading = true
            get<List<T>>(url = url, showLoading = false, bearer = bearer)
                .onSuccess { response ->
                    fetchedItems = response.obj
                    refreshedList(response.obj)
                }
                .onFailure { error ->
                    reportError(error)
                }
            isLoading = false
        }
    }

    val displayedItems = if (list.isNotEmpty()) list else (fetchedItems ?: emptyList())

    Column(modifier = modifier.fillMaxSize()) {
        if (isLoading) {
            AnimatedVisibility(
                visible = isLoading,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Text(stringResource(Res.string.Loading) + "...")
                }
            }
        } else {
            if (title.isNotEmpty()) {
                Row(modifier = Modifier.padding(bottom = 8.dp)) {
                    Text(
                        modifier = Modifier.align(Alignment.CenterVertically),
                        text = title,
                        fontSize = 24.sp,
                    )

                    Spacer(Modifier.weight(1f))

                    if (addClick != emptyFunction) {
                        IconButton(onClick = { addClick() }) {
                            Icon(
                                imageVector = TablerIcons.Outlined.Plus,
                                contentDescription = "Add list event",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }

                HorizontalDivider(
                    color = Color.Gray,
                    thickness = 1.dp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = refreshAction,
                modifier = Modifier.fillMaxSize()
            ) {
                if (displayedItems.isNotEmpty()) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(displayedItems.size) { index ->
                            itemContent(displayedItems[index])
                        }
                    }
                } else {
                    EmptyList(Modifier.fillMaxSize())
                }
            }
        }
    }
}

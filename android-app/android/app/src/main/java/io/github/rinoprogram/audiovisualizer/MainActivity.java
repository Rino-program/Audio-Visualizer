package io.github.rinoprogram.audiovisualizer;

import android.os.Bundle;
import android.webkit.WebView;

import com.getcapacitor.BridgeActivity;

import androidx.activity.OnBackPressedCallback;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class MainActivity extends BridgeActivity {
	private final OnBackPressedCallback backPressedCallback = new OnBackPressedCallback(true) {
		@Override
		public void handleOnBackPressed() {
			WebView webView = getBridge() != null ? getBridge().getWebView() : null;
			if (webView == null) {
				fallbackToSystemBack();
				return;
			}
			webView.evaluateJavascript(
				"(function(){try{return !!(window.handleAndroidBack && window.handleAndroidBack());}catch(e){return false;}})()",
				value -> {
					if (!"true".equals(value)) {
						runOnUiThread(MainActivity.this::fallbackToSystemBack);
					}
				}
			);
		}
	};

	@Override
	public void onCreate(Bundle savedInstanceState) {
		registerPlugin(LocalFolderImportPlugin.class);
		registerPlugin(MediaNotificationPlugin.class);
		registerPlugin(MediaLibraryPlugin.class);
		registerPlugin(MediaMetadataPlugin.class);
		super.onCreate(savedInstanceState);
		getOnBackPressedDispatcher().addCallback(this, backPressedCallback);
		applyImmersiveFullscreen();
		
		// WebView設定: バックグラウンド音声再生を有効化
		WebView webView = getBridge().getWebView();
		if (webView != null) {
			webView.getSettings().setMediaPlaybackRequiresUserGesture(false);
		}
	}

	@Override
	public void onResume() {
		super.onResume();
		applyImmersiveFullscreen();
	}

	@Override
	public void onWindowFocusChanged(boolean hasFocus) {
		super.onWindowFocusChanged(hasFocus);
		if (hasFocus) {
			applyImmersiveFullscreen();
		}
	}

	@Override
	public void onPause() {
		// バックグラウンド再生のため、WebViewのタイマーを停止しない
		super.onPause();
		// super.onPause() がWebViewのタイマーを止める場合があるため、
		// Capacitorの処理後に改めてタイマーを再開する。
		resumeWebViewTimers();
	}

	@Override
	public void onStop() {
		super.onStop();
		// 画面ロックやホーム遷移後も音声再生とJSの状態同期を維持する
		resumeWebViewTimers();
	}

	private void resumeWebViewTimers() {
		try {
			WebView webView = getBridge() != null ? getBridge().getWebView() : null;
			if (webView != null) {
				webView.resumeTimers();
			}
		} catch (Exception ignored) {
		}
	}

	private void fallbackToSystemBack() {
		// このコールバックを無効化して、通常の戻る動作（アプリ終了/バックグラウンド）へ委ねる
		backPressedCallback.setEnabled(false);
		getOnBackPressedDispatcher().onBackPressed();
	}

	private void applyImmersiveFullscreen() {
		try {
			WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
			WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(getWindow(), getWindow().getDecorView());
			if (controller != null) {
				controller.hide(WindowInsetsCompat.Type.systemBars());
				controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
			}
		} catch (Exception ignored) {
			// ignore
		}
	}
}

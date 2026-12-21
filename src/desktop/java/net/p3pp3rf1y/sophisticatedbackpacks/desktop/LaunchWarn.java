package net.p3pp3rf1y.sophisticatedbackpacks.desktop;

import javax.imageio.ImageIO;
import javax.swing.ImageIcon;
import javax.swing.JDialog;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Desktop;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Entry point that runs only when the mod jar itself is executed (double-click or {@code java -jar}).
 * <p>
 * Minecraft never executes this class: it is not a {@code @Mod} and nothing in the mod's game code
 * references it. Its only job is to explain to a player that a mod jar is not an executable program
 * and to point them at the project page for the correct installation steps.
 */
public final class LaunchWarn {
	private static final Logger LOGGER = Logger.getLogger(LaunchWarn.class.getName());

	public static final String MOD_NAME = "Futurum Backpacks";
	public static final String MOD_NAME_ZH = "把未来的背包带回现实";
	public static final String WINDOW_TITLE = MOD_NAME + "（" + MOD_NAME_ZH + "）";
	public static final String HELP_URL = "https://github.com/Long-Zixuan/SophisticatedBackpacks-1.7.10";

	/** The mod's own icon (the same one referenced by mcmod.info). No other artwork is used. */
	private static final String ICON_RESOURCE = "/assets/sophisticatedbackpacks/icon.png";
	private static final int MESSAGE_WIDTH = 1180;
	private static final int DIALOG_ICON_SIZE = 96;
	private static final int WINDOW_ICON_SIZE = 128;

	/** First line of every language block, in that language. */
	private static final String[] LANGUAGE_HEADINGS = {
			MOD_NAME ,
			MOD_NAME_ZH,
			MOD_NAME,
			MOD_NAME
	};

	private static final String[][] INTRO_MESSAGES = {
			{
					"You have tried to launch " + MOD_NAME + " (a Minecraft mod) directly, but it is not an executable program or mod installer. "
							+ "Instead, you must install Minecraft Forge for Minecraft 1.7.10, place this file in your mods directory, "
							+ "and then start the game with the Forge profile.",
					"If this is your first time installing a mod with Minecraft Forge, click the \"Help\" button to open the project page for an installation guide."
			},
			{
					"看起来你试图直接运行模组 " + MOD_NAME + "（" + MOD_NAME_ZH + "），但它并不是一个可执行程序或模组安装器。"
							+ "你需要先为 Minecraft 1.7.10 安装 Minecraft Forge，然后将这个文件放到你的 mods 文件夹中，并通过 Forge 配置启动游戏。",
					"如果这是你第一次使用 Minecraft Forge 安装模组，请点击“Help”按钮打开项目页面，查看安装说明。"
			},
			{
					MOD_NAME + "（Minecraft の MOD）を直接起動しようとしているようですが、これは実行可能なプログラムでも MOD インストーラーでもありません。"
							+ "Minecraft 1.7.10 用の Minecraft Forge をインストールしてから、このファイルを mods フォルダーに配置し、Forge のプロファイルでゲームを起動してください。",
					"Minecraft Forge を使って MOD をインストールするのが初めての場合は、「Help」ボタンをクリックしてプロジェクトページを開き、インストール方法を確認してください。"
			},
			{
					"Vous avez essayé de lancer " + MOD_NAME + " (un mod Minecraft) directement, mais ce n'est pas un programme exécutable ni un installateur de mod. "
							+ "Vous devez d'abord installer Minecraft Forge pour Minecraft 1.7.10, puis placer ce fichier dans votre dossier mods et lancer le jeu avec le profil Forge.",
					"Si c'est la première fois que vous installez un mod avec Minecraft Forge, cliquez sur le bouton « Help » pour ouvrir la page du projet et consulter le guide d'installation."
			}
	};

	private static final String[][] HELP_OPENED_MESSAGES = {
			{ "The " + MOD_NAME + " project page has been opened in your browser. If the page does not appear, please open this link manually:", HELP_URL },
			{ "已在浏览器中打开 " + MOD_NAME + " 的项目页面。如果页面没有显示，请手动打开此链接：", HELP_URL },
			{ MOD_NAME + " のプロジェクトページをブラウザで開きました。ページが表示されない場合は、次のリンクを手動で開いてください：", HELP_URL },
			{ "La page du projet " + MOD_NAME + " a été ouverte dans votre navigateur. Si la page ne s'affiche pas, veuillez ouvrir manuellement ce lien :", HELP_URL }
	};

	private static final String[][] HELP_FAILED_MESSAGES = {
			{ "Failed to open the default browser! Your system may be misconfigured. Please open this link manually:", HELP_URL },
			{ "无法打开默认浏览器！您的系统配置可能有问题。请手动打开此链接：", HELP_URL },
			{ "既定のブラウザを開けませんでした。システムの設定に問題がある可能性があります。次のリンクを手動で開いてください：", HELP_URL },
			{ "Impossible d'ouvrir le navigateur par défaut ! Votre système est peut-être mal configuré. Veuillez ouvrir manuellement ce lien :", HELP_URL }
	};

	private LaunchWarn() {
	}

	public static void main(String[] args) {
		System.setProperty("awt.useSystemAAFontSettings", "on");

		if (GraphicsEnvironment.isHeadless()) {
			System.err.println(buildPlainText(INTRO_MESSAGES));
			return;
		}

		SwingUtilities.invokeLater(new Runnable() {
			@Override
			public void run() {
				try {
					showGraphicalMessage();
				} catch (Throwable t) {
					LOGGER.log(Level.WARNING, "Unable to show the launch window; falling back to the console message.", t);
					System.err.println(buildPlainText(INTRO_MESSAGES));
				} finally {
					System.exit(0);
				}
			}
		});
	}

	private static void showGraphicalMessage() {
		trySetSystemLookAndFeel();

		Image modIcon = loadModIcon();
		ImageIcon dialogIcon = null;
		if (modIcon != null) {
			BufferedImage scaled = scaleIcon(modIcon, DIALOG_ICON_SIZE);
			if (scaled != null) {
				dialogIcon = new ImageIcon(scaled);
			}
		}

		Object[] options = { "Help", "Close" };
		Object selected = showDialog(buildHtml(INTRO_MESSAGES), JOptionPane.INFORMATION_MESSAGE, dialogIcon, options, options[0], modIcon);
		if (!"Help".equals(selected)) {
			return;
		}

		try {
			openInBrowser(HELP_URL);
			showDialog(buildHtml(HELP_OPENED_MESSAGES), JOptionPane.INFORMATION_MESSAGE, dialogIcon, null, null, modIcon);
		} catch (Exception e) {
			LOGGER.log(Level.WARNING, "Failed to open the default web browser for " + HELP_URL, e);
			showDialog(buildHtml(HELP_FAILED_MESSAGES), JOptionPane.WARNING_MESSAGE, dialogIcon, null, null, modIcon);
		}
	}

	private static Object showDialog(String message, int messageType, ImageIcon dialogIcon, Object[] options, Object initialValue, Image modIcon) {
		JOptionPane pane = new JOptionPane(message, messageType, JOptionPane.DEFAULT_OPTION, dialogIcon, options, initialValue);
		JDialog dialog = pane.createDialog(null, WINDOW_TITLE);
		dialog.setResizable(false);
		dialog.setIconImage(getWindowIcon(modIcon));
		dialog.setLocationRelativeTo(null);
		dialog.setVisible(true);
		return pane.getValue();
	}

	private static Image getWindowIcon(Image modIcon) {
		if (modIcon == null) {
			return null;
		}
		BufferedImage scaled = scaleIcon(modIcon, WINDOW_ICON_SIZE);
		return scaled != null ? scaled : modIcon;
	}

	private static void trySetSystemLookAndFeel() {
		try {
			UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
		} catch (Exception ignored) {
			// The default Swing look and feel is a perfectly fine fallback.
		}
		Font buttonFont = UIManager.getFont("Button.font");
		if (buttonFont != null) {
			UIManager.put("Button.font", buttonFont.deriveFont(14f));
		}
	}

	private static Image loadModIcon() {
		URL resource = LaunchWarn.class.getResource(ICON_RESOURCE);
		if (resource == null) {
			LOGGER.warning("Mod icon resource not found: " + ICON_RESOURCE);
			return null;
		}
		try {
			return ImageIO.read(resource);
		} catch (IOException e) {
			LOGGER.log(Level.WARNING, "Failed to load the mod icon: " + ICON_RESOURCE, e);
			return null;
		}
	}

	private static BufferedImage scaleIcon(Image source, int targetSize) {
		int width = source.getWidth(null);
		int height = source.getHeight(null);
		if (width <= 0 || height <= 0) {
			return null;
		}
		double scale = Math.min((double) targetSize / (double) width, (double) targetSize / (double) height);
		int scaledWidth = Math.max(1, (int) Math.round(width * scale));
		int scaledHeight = Math.max(1, (int) Math.round(height * scale));
		BufferedImage result = new BufferedImage(scaledWidth, scaledHeight, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = result.createGraphics();
		try {
			graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
			graphics.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
			graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
			graphics.drawImage(source, 0, 0, scaledWidth, scaledHeight, null);
		} finally {
			graphics.dispose();
		}
		return result;
	}

	private static String buildHtml(String[][] messageGroups) {
		StringBuilder html = new StringBuilder(4096);
		html.append("<html><body><table width='").append(MESSAGE_WIDTH)
				.append("' border='0' cellpadding='0' cellspacing='0'><tr><td>");
		for (int group = 0; group < messageGroups.length; group++) {
			html.append("<p style='margin-top: 0; margin-bottom: 8px;'><b><font size='5'>")
					.append(escapeHtml(LANGUAGE_HEADINGS[group]))
					.append("</font></b></p>");
			for (String paragraph : messageGroups[group]) {
				html.append("<p style='margin-top: 0; margin-bottom: 8px;'><font size='4'>")
						.append(escapeHtml(paragraph))
						.append("</font></p>");
			}
			if (group < messageGroups.length - 1) {
				html.append("<br>");
			}
		}
		html.append("</td></tr></table></body></html>");
		return html.toString();
	}

	private static String buildPlainText(String[][] messageGroups) {
		StringBuilder text = new StringBuilder(2048);
		for (int group = 0; group < messageGroups.length; group++) {
			text.append(System.lineSeparator());
			text.append(LANGUAGE_HEADINGS[group]).append(System.lineSeparator());
			for (String paragraph : messageGroups[group]) {
				text.append(paragraph).append(System.lineSeparator());
			}
		}
		return text.toString();
	}

	private static String escapeHtml(String text) {
		return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
	}

	/**
	 * Opens the project page in the user's default browser. Windows and macOS use the JDK's
	 * Desktop API first; Linux desktops use xdg-open first because some OpenJDK builds do not
	 * provide a working Desktop.BROWSE implementation there.
	 */
	private static void openInBrowser(String url) throws IOException {
		String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);

		if (osName.contains("linux")) {
			try {
				Process process = new ProcessBuilder("xdg-open", url).redirectErrorStream(true).start();
				try {
					// A still-running xdg-open has already handed the URL over; do not make the dialog wait for the browser.
					if (!process.waitFor(5, TimeUnit.SECONDS) || process.exitValue() == 0) {
						return;
					}
					throw new IOException("xdg-open exited with code " + process.exitValue());
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					throw new IOException("Interrupted while opening the default browser.", e);
				}
			} catch (IOException xdgError) {
				LOGGER.log(Level.FINE, "xdg-open did not work, trying java.awt.Desktop instead.", xdgError);
			}
		}

		try {
			if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
				Desktop.getDesktop().browse(URI.create(url));
				return;
			}
		} catch (Exception desktopError) {
			LOGGER.log(Level.FINE, "java.awt.Desktop could not open the browser.", desktopError);
		}

		if (osName.contains("win")) {
			new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
			return;
		}
		if (osName.contains("mac")) {
			new ProcessBuilder("open", url).start();
			return;
		}

		throw new IOException("No supported way to open a browser was found.");
	}
}

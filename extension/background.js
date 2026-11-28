const MENU_ID = "translate-darija";

chrome.runtime.onInstalled.addListener(() => {
  // Entrée du menu clic droit, visible seulement quand du texte est sélectionné
  chrome.contextMenus.create({
    id: MENU_ID,
    title: 'Traduire en Darija : "%s"',
    contexts: ["selection"]
  });

  // Un clic sur l'icône de l'extension ouvre aussi le panneau
  chrome.sidePanel.setPanelBehavior({ openPanelOnActionClick: true });
});

chrome.contextMenus.onClicked.addListener((info, tab) => {
  if (info.menuItemId !== MENU_ID) return;

  // IMPORTANT : ouvrir le panneau en premier, sans "await" avant,
  // car Chrome n'autorise l'ouverture que dans la foulée d'un geste de l'utilisateur.
  chrome.sidePanel.open({ windowId: tab.windowId });

  // Déposer le texte sélectionné pour que le panneau le récupère
  chrome.storage.session.set({ pendingText: info.selectionText });
});
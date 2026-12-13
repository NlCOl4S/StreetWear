const auth0Config = {
  domain: "dev-j1y76asyf71m532s.us.auth0.com",
  clientId: "qITHXcNLf5DY4PQne2ccEkuRFV94rNUC",
  cacheLocation: "localstorage",
  authorizationParams: {
    redirect_uri: window.location.origin,
    audience: "https://api.streetwear.com",
  },
};

let auth0Client;
let auth0Initialization;

function initializeAuth0() {
  if (!auth0Initialization) {
    auth0Initialization = (async () => {
      auth0Client = await auth0.createAuth0Client(auth0Config);

      if (
        window.location.search.includes("code=") &&
        window.location.search.includes("state=")
      ) {
        await auth0Client.handleRedirectCallback();

        window.history.replaceState(
          {},
          document.title,
          window.location.pathname,
        );
      }

      return auth0Client;
    })();
  }

  return auth0Initialization;
}

async function login() {
  await auth0Client.loginWithRedirect();
}

async function logout() {
  await auth0Client.logout({
    logoutParams: {
      returnTo: window.location.origin,
    },
  });
}

async function getAccessToken() {
  return await auth0Client.getTokenSilently();
}

async function updateUI() {
  const userIcon = document.getElementById("icono-usuario");
  if (!userIcon) return;

  let profileMenu = document.getElementById("profile-menu");

  if (!profileMenu) {
    profileMenu = document.createElement("div");
    profileMenu.id = "profile-menu";
    profileMenu.className = "profile-menu";
    profileMenu.hidden = true;
    userIcon.parentElement.appendChild(profileMenu);
  }

  const isAuthenticated = await auth0Client.isAuthenticated();

  if (isAuthenticated) {
    const user = await auth0Client.getUser();

    profileMenu.innerHTML = `
            <p class="profile-email">${user.email || ""}</p>
            <button id="logout-button" type="button">Cerrar sesión</button>
        `;

    document.getElementById("logout-button").onclick = logout;
  } else {
    profileMenu.innerHTML = `<p>Inicia sesión para continuar</p>`;
  }

  return profileMenu;
}

window.addEventListener("DOMContentLoaded", async () => {
  await initializeAuth0();

  const userIcon = document.getElementById("icono-usuario");

  if (userIcon) {
    userIcon.addEventListener("click", async () => {
      const searchPanel = document.getElementById("search-panel");
      const searchOverlay = document.getElementById("search-overlay");

      if (searchPanel) searchPanel.hidden = true;
      if (searchOverlay) searchOverlay.hidden = true;

      const isAuthenticated = await auth0Client.isAuthenticated();

      if (!isAuthenticated) {
        await login();
        return;
      }

      const profileMenu = await updateUI();
      profileMenu.hidden = !profileMenu.hidden;
    });
  }
});

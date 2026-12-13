(() => {
  const API_URL = "http://localhost:8620";

  const iconoBusqueda = document.getElementById("icono-busqueda");
  const header = document.querySelector("header");

  if (!iconoBusqueda || !header) {
    return;
  }

  const panelBusqueda = document.createElement("section");
  panelBusqueda.className = "search-panel";
  panelBusqueda.hidden = true;

  const inputBusqueda = document.createElement("input");
  inputBusqueda.type = "search";
  inputBusqueda.className = "search-input";
  inputBusqueda.placeholder = "Buscar productos...";
  inputBusqueda.setAttribute("aria-label", "Buscar productos");

  const resultados = document.createElement("div");
  resultados.className = "search-results";

  panelBusqueda.append(inputBusqueda, resultados);

  const overlayBusqueda = document.createElement("div");
  overlayBusqueda.className = "search-overlay";
  overlayBusqueda.hidden = true;

  document.body.appendChild(overlayBusqueda);

  header.insertAdjacentElement("afterend", panelBusqueda);
  let productos = [];
  let productosCargados = false;

  const imagenesProductos = {
    36: "img/pantalonclaro.jpeg",
    37: "img/buzonegro.jpeg",
    38: "img/chaquetapuffer.jpeg",
    39: "img/camisetanegra.jpeg",
    40: "img/chaquetacuero.jpeg",
    41: "img/chaquetatrucker.jpeg",
  };

  function normalizar(texto) {
    return texto
      .toLowerCase()
      .normalize("NFD")
      .replace(/[\u0300-\u036f]/g, "");
  }

  async function cargarProductos() {
    resultados.textContent = "Cargando productos...";

    try {
      const response = await fetch(`${API_URL}/products`);

      if (!response.ok) {
        throw new Error("No se pudieron obtener los productos.");
      }

      productos = await response.json();
      productosCargados = true;

      mostrarResultados(inputBusqueda.value);
    } catch (error) {
      console.error("Error al cargar productos:", error);
      resultados.textContent = "No fue posible cargar los productos.";
    }
  }

  function mostrarResultados(texto) {
    resultados.replaceChildren();

    const busqueda = normalizar(texto.trim());
    if (!busqueda) {
      return;
    }

    const coincidencias = productos.filter((producto) => {
      const nombre = normalizar(producto.name);
      const descripcion = normalizar(producto.description);
      const categoria = normalizar(producto.category);

      return (
        nombre.includes(busqueda) ||
        descripcion.includes(busqueda) ||
        categoria.includes(busqueda)
      );
    });

    if (coincidencias.length === 0) {
      resultados.textContent = "No se encontraron productos.";
      return;
    }

    coincidencias.forEach((producto) => {
      const enlace = document.createElement("a");
      enlace.className = "search-result";
      enlace.href = `producto.html?id=${producto.id}`;

      const imagen = document.createElement("img");
      imagen.src = imagenesProductos[producto.id];
      imagen.alt = producto.name;

      const informacion = document.createElement("div");
      informacion.className = "search-result-info";

      const nombre = document.createElement("span");
      nombre.className = "search-result-name";
      nombre.textContent = producto.name;

      const precio = document.createElement("span");
      precio.className = "search-result-price";
      precio.textContent = producto.price.toLocaleString("es-CO", {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0,
      });

      informacion.append(nombre, precio);
      enlace.append(imagen, informacion);

      resultados.appendChild(enlace);
    });
  }

  iconoBusqueda.addEventListener("click", async () => {
    const profileMenu = document.getElementById("profile-menu");

    if (profileMenu) {
      profileMenu.hidden = true;
    }

    const abrir = panelBusqueda.hidden;

    panelBusqueda.hidden = !abrir;
    overlayBusqueda.hidden = !abrir;

    if (abrir) {
      inputBusqueda.focus();

      if (!productosCargados) {
        await cargarProductos();
      } else {
        mostrarResultados(inputBusqueda.value);
      }
    }
  });

  overlayBusqueda.addEventListener("click", () => {
    panelBusqueda.hidden = true;
    overlayBusqueda.hidden = true;

    const profileMenu = document.getElementById("profile-menu");

    if (profileMenu) {
      profileMenu.hidden = true;
    }
  });

  inputBusqueda.addEventListener("input", () => {
    if (productosCargados) {
      mostrarResultados(inputBusqueda.value);
    }
  });
})();

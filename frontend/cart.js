function mostrarCarrito(cart) {
  const contenedor = document.getElementById("carrito-productos");
  const totalElemento = document.getElementById("carrito-total");

  contenedor.replaceChildren();

  const items = cart.items || [];

  if (items.length === 0) {
    const mensaje = document.createElement("p");
    mensaje.textContent = "Tu carrito está vacío.";
    contenedor.appendChild(mensaje);
    totalElemento.textContent = "$0";
    return;
  }

  let total = 0;

  items.forEach((item) => {
    const producto = document.createElement("article");
    producto.style.display = "flex";
    producto.style.justifyContent = "space-between";
    producto.style.alignItems = "center";
    producto.style.gap = "20px";
    const imagen = document.createElement("img");

    const imagenesPorColor = {
      Negro: "img/camisetanegra.jpg",
      Blanco: "img/camisetablanca.jpg",
      Beige: "img/camisetabeige.jpg",
    };

    if (item.productName === "Camiseta boxy fit") {
      imagen.src = imagenesPorColor[item.color];
      imagen.alt = `Camiseta boxy fit ${item.color}`;
      imagen.style.width = "160px";
      imagen.style.height = "160px";
      imagen.style.objectFit = "cover";
      imagen.style.display = "block";
    }

    const nombre = document.createElement("h3");
    const detalle = document.createElement("p");

    const cantidad = document.createElement("div");
    cantidad.style.display = "flex";
    cantidad.style.alignItems = "center";
    cantidad.style.gap = "12px";

    const botonRestar = document.createElement("button");
    botonRestar.textContent = "−";
    botonRestar.type = "button";

    const numeroCantidad = document.createElement("span");
    numeroCantidad.textContent = item.quantity;

    const botonSumar = document.createElement("button");
    botonSumar.textContent = "+";
    botonSumar.type = "button";

    botonRestar.disabled = item.quantity <= 1;

    botonRestar.addEventListener("click", async () => {
      await actualizarCantidad(item.id, item.quantity - 1);
    });

    botonSumar.addEventListener("click", async () => {
      await actualizarCantidad(item.id, item.quantity + 1);
    });

    cantidad.append(botonRestar, numeroCantidad, botonSumar);

    const subtotal = document.createElement("p");

    nombre.textContent = item.productName;
    detalle.textContent = `Color: ${item.color} | Talla: ${item.size}`;

    const subtotalNumerico = Number(item.subtotal);
    total += subtotalNumerico;

    subtotal.textContent = `Subtotal: ${subtotalNumerico.toLocaleString(
      "es-CO",
      {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0,
      },
    )}`;

    const botonEliminar = document.createElement("button");
    botonEliminar.textContent = "Eliminar";
    botonEliminar.type = "button";

    botonEliminar.addEventListener("click", async () => {
      await eliminarItem(item.id);
    });

    const detalles = document.createElement("div");

    detalles.append(nombre, detalle, cantidad, subtotal, botonEliminar);

    if (imagen.src) {
      imagen.style.width = "160px";
      imagen.style.height = "160px";
      imagen.style.objectFit = "cover";
      imagen.style.flexShrink = "0";

      producto.append(detalles, imagen);
    } else {
      producto.appendChild(detalles);
    }
    contenedor.appendChild(producto);
  });

  totalElemento.textContent = total.toLocaleString("es-CO", {
    style: "currency",
    currency: "COP",
    maximumFractionDigits: 0,
  });
}

async function actualizarCantidad(itemId, nuevaCantidad) {
  try {
    const token = await getAccessToken();

    const response = await fetch(
      `${API_URL}/cart/items/${itemId}?quantity=${nuevaCantidad}`,
      {
        method: "PATCH",
        headers: {
          Authorization: `Bearer ${token}`,
        },
      },
    );

    if (!response.ok) {
      throw new Error("No se pudo actualizar la cantidad");
    }

    const cart = await response.json();

    mostrarCarrito(cart);
  } catch (error) {
    console.error("Error al actualizar la cantidad:", error);
  }
}

async function eliminarItem(itemId) {
  try {
    const token = await getAccessToken();

    const response = await fetch(`${API_URL}/cart/items/${itemId}`, {
      method: "DELETE",
      headers: {
        Authorization: `Bearer ${token}`,
      },
    });

    if (!response.ok) {
      throw new Error("No se pudo eliminar el producto");
    }

    await getCart();
  } catch (error) {
    console.error("Error al eliminar el producto:", error);
  }
}

async function getCart() {
  try {
    if (!(await auth0Client.isAuthenticated())) {
      await login();
      return;
    }

    const token = await getAccessToken();

    const response = await fetch(`${API_URL}/cart/me`, {
      method: "GET",
      headers: {
        Authorization: `Bearer ${token}`,
      },
    });

    if (!response.ok) {
      throw new Error("Error al obtener el carrito");
    }

    const cart = await response.json();
    console.log("Carrito obtenido:", cart);

    mostrarCarrito(cart);
  } catch (error) {
    console.error("Error al cargar el carrito:", error);
  }
}

window.addEventListener("DOMContentLoaded", async () => {
  await initializeAuth0();
  await getCart();
});

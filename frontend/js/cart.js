function mostrarCarrito(cart) {
  const contenedor = document.getElementById("carrito-productos");
  const totalElemento = document.getElementById("carrito-total");

  contenedor.replaceChildren();

  const items = cart.items || [];

  if (items.length === 0) {
    const mensaje = document.createElement("p");
    mensaje.className = "carrito-vacio";
    mensaje.textContent = "Tu carrito está vacío.";
    contenedor.appendChild(mensaje);
    totalElemento.textContent = "$0";
    return;
  }

  let total = 0;

  const imagenesPorProducto = {
    "Pantalón super baggy": {
      "Azul claro": "img/pantalonclaro.jpeg",
      Denim: "img/pantalondenim.jpeg",
      Negro: "img/pantalonnegro.jpeg",
    },
    "Buzo boxy": {
      Blanco: "img/buzoblanco.jpeg",
      Gris: "img/buzogris.jpeg",
      Negro: "img/buzonegro.jpeg",
    },
    "Chaqueta puffer": {
      Negro: "img/chaquetapuffer.jpeg",
    },
    "Camiseta boxy fit": {
      Negro: "img/camisetanegra.jpeg",
      Blanco: "img/camisetablanca.jpeg",
      Beige: "img/camisetabeige.jpeg",
    },
    "Chaqueta boxy de cuero": {
      Negro: "img/chaquetacuero.jpeg",
    },
    "Chaqueta trucker denim": {
      Denim: "img/chaquetatrucker.jpeg",
    },
  };

  items.forEach((item) => {
    const producto = document.createElement("article");
    producto.className = "carrito-producto";

    const imagen = document.createElement("img");
    imagen.className = "carrito-producto-imagen";

    const imagenProducto = imagenesPorProducto[item.productName]?.[item.color];

    if (imagenProducto) {
      imagen.src = imagenProducto;
      imagen.alt = `${item.productName} ${item.color}`;
    }

    const detalles = document.createElement("div");
    detalles.className = "carrito-producto-detalles";

    const nombre = document.createElement("h3");
    nombre.className = "carrito-producto-nombre";
    nombre.textContent = item.productName;

    const descripcion = document.createElement("p");
    descripcion.className = "carrito-producto-descripcion";
    descripcion.textContent = `Color: ${item.color} | Talla: ${item.size}`;

    const cantidad = document.createElement("div");
    cantidad.className = "carrito-cantidad";

    const botonRestar = document.createElement("button");
    botonRestar.textContent = "−";
    botonRestar.type = "button";
    botonRestar.setAttribute("aria-label", "Reducir cantidad");

    const numeroCantidad = document.createElement("span");
    numeroCantidad.textContent = item.quantity;

    const botonSumar = document.createElement("button");
    botonSumar.textContent = "+";
    botonSumar.type = "button";
    botonSumar.setAttribute("aria-label", "Aumentar cantidad");

    botonRestar.addEventListener("click", async () => {
      if (item.quantity === 1) {
        await eliminarItem(item.id);
      } else {
        await actualizarCantidad(item.id, item.quantity - 1);
      }
    });

    botonSumar.addEventListener("click", async () => {
      await actualizarCantidad(item.id, item.quantity + 1);
    });

    cantidad.append(botonRestar, numeroCantidad, botonSumar);

    const subtotalNumerico = Number(item.subtotal);
    total += subtotalNumerico;

    const subtotal = document.createElement("p");
    subtotal.className = "carrito-producto-subtotal";
    subtotal.textContent = `Subtotal: ${subtotalNumerico.toLocaleString(
      "es-CO",
      {
        style: "currency",
        currency: "COP",
        maximumFractionDigits: 0,
      },
    )}`;

    const botonEliminar = document.createElement("button");
    botonEliminar.className = "carrito-eliminar";
    botonEliminar.textContent = "Eliminar artículo";
    botonEliminar.type = "button";

    botonEliminar.addEventListener("click", async () => {
      await eliminarItem(item.id);
    });

    detalles.append(nombre, descripcion, cantidad, subtotal, botonEliminar);

    if (imagenProducto) {
      producto.append(imagen, detalles);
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

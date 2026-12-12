
const iconoCarrito = document.getElementById("icono-carrito");

if (iconoCarrito) {
    iconoCarrito.addEventListener("click", () => {
        window.location.href = "carrito.html";
    });
}

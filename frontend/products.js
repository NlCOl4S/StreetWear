const API_URL = "http://localhost:8620";

async function getProducts() {
    try {
        const response = await fetch(`${API_URL}/products`);

        if (!response.ok) {
            throw new Error("Error al obtener los productos");
        }

        const products = await response.json();

        console.log("Productos obtenidos:", products);

        return products;

    } catch (error) {
        console.error("Error:", error);
    }

}
    getProducts();

    async function getProductVariants(productId) {
    try {
        const response = await fetch(`${API_URL}/productvariants/product/${productId}`);

        if (!response.ok) {
            throw new Error("Error al obtener las variantes");
        }

        const variants = await response.json();

        console.log("Variantes obtenidas:", variants);

        return variants;

    } catch (error) {
        console.error("Error:", error);
    }
}

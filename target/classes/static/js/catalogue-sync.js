(function () {
    "use strict";

    let synchronizationStarted = false;

    async function synchronizePerfumes() {

        if (synchronizationStarted) {
            return;
        }

        synchronizationStarted = true;

        try {
            console.log("Starting perfume database synchronization...");

            // Check perfume data
            if (typeof staticProductData === "undefined") {
                console.error(
                    "ERROR: staticProductData not found. Check perfumes.html."
                );
                return;
            }

            if (!Array.isArray(staticProductData) ||
                staticProductData.length === 0) {
                console.error("ERROR: No static perfume data found.");
                return;
            }

            // Prepare perfume data for Spring Boot
            const perfumes = staticProductData.map(function (product) {
                return {
                    name: product.name,
                    brand: product.brand,
                    price: Number(product.price),
                    category: product.category,
                    description: product.description || "",
                    imagePath: product.image || "",
                    stock: 20
                };
            });

            console.log(
                "Total perfumes to synchronize:",
                perfumes.length
            );

            // Send data to the Spring Boot API
            const response = await fetch(
                "/api/catalogue/sync-perfumes",
                {
                    method: "POST",
                    headers: {
                        "Content-Type": "application/json",
                        "Accept": "text/plain"
                    },
                    credentials: "same-origin",
                    body: JSON.stringify(perfumes)
                }
            );

            const responseText = await response.text();

            console.log("Server response:", responseText);

            if (!response.ok) {
                throw new Error(
                    "HTTP " + response.status + ": " + responseText
                );
            }

            console.log("Perfume synchronization successful!");

            // Reload perfumes from database
            if (typeof loadDatabasePerfumes === "function") {
                await loadDatabasePerfumes();
            }

            // Refresh the perfume catalogue
            if (typeof renderProducts === "function") {
                renderProducts();
            }

            if (typeof openCategoryFromURL === "function") {
                openCategoryFromURL();
            }

            if (typeof sortProducts === "function") {
                sortProducts();
            }

            if (typeof filterProducts === "function") {
                filterProducts();
            }

            if (typeof updateCartCount === "function") {
                updateCartCount();
            }

            console.log("Perfume catalogue refreshed.");

        } catch (error) {
            console.error(
                "Perfume synchronization failed:",
                error
            );
        }
    }

    // Run synchronization after the page loads
    window.addEventListener("load", function () {
        synchronizePerfumes();
    });

})();
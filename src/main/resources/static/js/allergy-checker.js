/* ============================================================
   ONLINE PERFUME & GIFTING HUB
   SMART ALLERGY CHECKER
   ============================================================

   BEHAVIOUR:

   1. Read the user's saved allergy preferences.
   2. Fetch the perfume ingredient record from Spring Boot.
   3. If a selected ingredient matches:
      Show an attractive SweetAlert warning.
   4. If no selected ingredient matches:
      Add to cart without an allergy popup.
   5. If there is no ingredient record:
      Do not show an allergy popup; allow the cart flow.
   6. If the user cancels a matching warning:
      Do not add the perfume to the cart.

   IMPORTANT:
   NOT_VERIFIED and DEMO ONLY ingredients are fictional
   or unverified project data. They must not be used to
   assess the safety of real perfume products.
   ============================================================ */

(function () {

    "use strict";


    /* ========================================================
       1. CONFIGURATION
    ======================================================== */

    const API_BASE = "/api/perfume-ingredients/";


    /* ========================================================
       2. NORMALIZE TEXT
    ======================================================== */

    function normalizeText(value) {

        return String(value == null ? "" : value)
            .normalize("NFKC")
            .trim()
            .toLowerCase()
            .replace(/\s+/g, " ");

    }


    function normalizeKey(value) {

        return normalizeText(value)
            .replace(/[^a-z0-9]/g, "");

    }


    /* ========================================================
       3. GET CURRENT USER EMAIL
    ======================================================== */

    function getCurrentUserEmail() {

        const email = document.body
            ? document.body.getAttribute("data-user-email")
            : "";

        const normalized = normalizeText(email);

        if (
            !normalized ||
            normalized === "null" ||
            normalized === "undefined"
        ) {
            return "";
        }

        return normalized;
    }


    /* ========================================================
       4. ALLERGY PREFERENCE STORAGE KEYS
    ======================================================== */

    function getPreferenceStorageKeys() {

        const email = getCurrentUserEmail();

        const keys = [];

        if (email) {

            keys.push(
                "allergyPreferences_" + email
            );


            /*
             * Find an existing account-specific key even
             * if the email's letter case is different.
             */

            for (
                let index = 0;
                index < localStorage.length;
                index++
            ) {

                const storedKey = localStorage.key(index);

                if (!storedKey) {
                    continue;
                }

                const prefix = "allergyPreferences_";

                if (
                    storedKey.toLowerCase().startsWith(
                        prefix.toLowerCase()
                    )
                ) {

                    const storedEmail =
                        storedKey.substring(prefix.length);

                    if (
                        storedEmail.toLowerCase() ===
                        email.toLowerCase()
                    ) {

                        keys.push(storedKey);
                    }
                }
            }
        }


        /*
         * Compatibility with previously saved preferences.
         */

        keys.push("allergyPreferences");
        keys.push("allergyPreferences_");
        keys.push("allergyPreferences_guest");

        return Array.from(new Set(keys));
    }


    /* ========================================================
       5. COLLECT SELECTED INGREDIENTS
    ======================================================== */

    function collectSelectedIngredients(
        data,
        result,
        depth
    ) {

        if (
            data === null ||
            data === undefined ||
            depth > 8
        ) {
            return;
        }


        /*
         * Format:
         * ["Linalool", "Limonene"]
         */

        if (Array.isArray(data)) {

            data.forEach(function (item) {

                if (
                    typeof item === "string" &&
                    item.trim()
                ) {

                    result.push(item.trim());

                    return;
                }


                if (
                    item &&
                    typeof item === "object"
                ) {

                    const selected =
                        item.selected === true ||
                        item.checked === true ||
                        item.enabled === true;


                    if (selected) {

                        const name =
                            item.name ||
                            item.ingredient ||
                            item.label ||
                            item.value;

                        if (
                            typeof name === "string" &&
                            name.trim()
                        ) {

                            result.push(name.trim());
                        }
                    }
                }

            });

            return;
        }


        if (typeof data !== "object") {
            return;
        }


        /*
         * Format:
         * { "Linalool": true, "Limonene": false }
         */

        const ignoredKeys = [
            "email",
            "username",
            "userid",
            "selected",
            "checked",
            "enabled",
            "isselected",
            "createdat",
            "updatedat",
            "timestamp",
            "version"
        ];


        const ingredientArrayKeys = [
            "ingredients",
            "preferences",
            "selectedingredients",
            "selectedallergens",
            "allergens",
            "customingredients",
            "customallergens",
            "selected",
            "allergyingredients"
        ];


        /*
         * Format:
         * {
         *   "name": "Linalool",
         *   "selected": true
         * }
         */

        const objectHasName =
            typeof data.name === "string" ||
            typeof data.ingredient === "string" ||
            typeof data.label === "string";


        const objectIsSelected =
            data.selected === true ||
            data.checked === true ||
            data.enabled === true;


        if (objectHasName && objectIsSelected) {

            const name =
                data.name ||
                data.ingredient ||
                data.label;

            if (name && name.trim()) {
                result.push(name.trim());
            }

            return;
        }


        Object.keys(data).forEach(function (key) {

            const value = data[key];

            const normalizedKey = normalizeKey(key);


            if (ignoredKeys.includes(normalizedKey)) {
                return;
            }


            /*
             * Handle ingredient-selection arrays.
             */

            if (
                ingredientArrayKeys.includes(normalizedKey)
            ) {

                collectSelectedIngredients(
                    value,
                    result,
                    depth + 1
                );

                return;
            }


            /*
             * A directly selected ingredient.
             */

            if (typeof value === "boolean") {

                if (value) {
                    result.push(key);
                }

                return;
            }


            /*
             * Handle nested preference objects.
             */

            if (
                value &&
                typeof value === "object"
            ) {

                collectSelectedIngredients(
                    value,
                    result,
                    depth + 1
                );
            }

        });
    }


    /* ========================================================
       6. LOAD SAVED ALLERGY PREFERENCES
    ======================================================== */

    function getAllergyPreferences() {

        const storageKeys =
            getPreferenceStorageKeys();


        for (const storageKey of storageKeys) {

            try {

                const savedData =
                    localStorage.getItem(storageKey);

                if (!savedData) {
                    continue;
                }


                const parsedData =
                    JSON.parse(savedData);


                const selectedIngredients = [];

                collectSelectedIngredients(
                    parsedData,
                    selectedIngredients,
                    0
                );


                const uniquePreferences = Array.from(
                    new Set(
                        selectedIngredients
                            .map(normalizeText)
                            .filter(Boolean)
                    )
                );


                if (uniquePreferences.length > 0) {

                    return uniquePreferences;
                }

            } catch (error) {

                console.warn(
                    "Could not read allergy preferences:",
                    storageKey,
                    error
                );
            }
        }


        return [];
    }


    /* ========================================================
       7. FETCH PERFUME INFORMATION FROM THE DATABASE
    ======================================================== */

    async function getPerfumeIngredientInfo(productName) {

        const response = await fetch(
            API_BASE + encodeURIComponent(productName),
            {
                method: "GET",

                headers: {
                    "Accept": "application/json"
                },

                credentials: "same-origin"
            }
        );


        if (response.status === 404) {

            return null;
        }


        if (!response.ok) {

            throw new Error(
                "Ingredient API returned HTTP " +
                response.status
            );
        }


        return await response.json();
    }


    /* ========================================================
       8. INGREDIENT ALIASES
    ======================================================== */

    function getIngredientAliases(preference) {

        const key = normalizeKey(preference);


        const aliases = {

            "linalool": [
                "linalool"
            ],

            "limonene": [
                "limonene"
            ],

            "citronellol": [
                "citronellol"
            ],

            "geraniol": [
                "geraniol"
            ],

            "eugenol": [
                "eugenol"
            ],

            "cinnamal": [
                "cinnamal",
                "cinnamaldehyde"
            ],

            "coumarin": [
                "coumarin"
            ],

            "fragranceparfum": [
                "fragrance",
                "parfum",
                "perfume"
            ]

        };


        /*
         * Custom ingredients are compared by their name.
         */

        return aliases[key] || [preference];
    }


    /* ========================================================
       9. WHOLE-INGREDIENT MATCHING
    ======================================================== */

    function escapeRegExp(value) {

        return String(value).replace(
            /[.*+?^${}()|[\]\\]/g,
            "\\$&"
        );
    }


    function containsWholeIngredient(
        ingredientText,
        selectedIngredient
    ) {

        const text = normalizeText(ingredientText);

        const term = normalizeText(selectedIngredient);

        if (!text || !term) {
            return false;
        }


        const escapedTerm = escapeRegExp(term);


        /*
         * Avoid accidental partial matches.
         * For example, "rose" should not match a longer
         * unrelated word that merely contains "rose".
         */

        const pattern = new RegExp(
            "(^|[^a-z0-9])" +
            escapedTerm +
            "($|[^a-z0-9])",
            "i"
        );


        return pattern.test(text);
    }


    /* ========================================================
       10. FIND MATCHING INGREDIENTS
    ======================================================== */

    function findMatchingIngredients(
        selectedPreferences,
        productIngredientText
    ) {

        const matches = [];


        selectedPreferences.forEach(function (preference) {

            const aliases =
                getIngredientAliases(preference);


            const matched = aliases.some(function (alias) {

                return containsWholeIngredient(
                    productIngredientText,
                    alias
                );
            });


            if (matched) {

                matches.push(preference);
            }

        });


        return Array.from(new Set(matches));
    }


    /* ========================================================
       11. SWEETALERT2 POPUP
    ======================================================== */

    async function showAllergyWarning(
        productName,
        matchedIngredients,
        verificationStatus
    ) {

        /*
         * Never display the old browser window.confirm popup.
         */

        if (
            !window.Swal ||
            typeof window.Swal.fire !== "function"
        ) {

            console.error(
                "SweetAlert2 could not load. Cannot show the allergy warning."
            );

            /*
             * A matching warning could not be displayed,
             * so do not silently proceed with the cart update.
             */

            return false;
        }


        const status =
            String(
                verificationStatus || "NOT_VERIFIED"
            ).toUpperCase();


        let additionalInformation = "";


        if (status !== "VERIFIED") {

            additionalInformation =
                "\n\nImportant: This product's ingredient record is " +
                status +
                ". It may contain fictional or incomplete project data. " +
                "It is not a reliable assessment of the real perfume.";
        }


        const message =
            "Your saved allergy preferences include: " +
            matchedIngredients.join(", ") +
            ".\n\nA matching ingredient was found in the database record " +
            "for \"" +
            productName +
            "\"." +
            additionalInformation;


        const result = await window.Swal.fire({

            icon: "warning",

            title: "Potential Allergy Concern",

            text: message,

            showCancelButton: true,

            confirmButtonText: "Continue Anyway",

            cancelButtonText: "Cancel",

            reverseButtons: true,

            focusCancel: true,

            allowOutsideClick: false,

            background: "#FFF8F3",

            color: "#4A2929",

            iconColor: "#B86F6F",

            confirmButtonColor: "#7C4141",

            cancelButtonColor: "#A68C83",

            customClass: {

                popup: "allergy-swal-popup",

                title: "allergy-swal-title",

                htmlContainer: "allergy-swal-text"

            }

        });


        /*
         * true only when the customer selects Continue Anyway.
         * false when Cancel is selected.
         */

        return result.isConfirmed === true;
    }


    /* ========================================================
       12. MAIN FUNCTION CALLED BEFORE ADD TO CART
    ======================================================== */

    window.confirmPerfumeAllergy = async function (productName) {

        try {

            /*
             * STEP A:
             * Get the ingredients selected by the user.
             */

            const selectedPreferences =
                getAllergyPreferences();


            /*
             * No saved preferences:
             * Add to cart immediately without a popup.
             */

            if (selectedPreferences.length === 0) {

                return true;
            }


            /*
             * STEP B:
             * Retrieve the product's ingredient data.
             */

            let record = null;


            try {

                record =
                    await getPerfumeIngredientInfo(
                        productName
                    );

            } catch (error) {

                console.error(
                    "Could not retrieve perfume ingredients:",
                    error
                );


                /*
                 * In this college-project demo mode, a missing
                 * API response does not create an allergy popup.
                 *
                 * This is not a safe policy for a real shopping
                 * application, where unknown products should be
                 * treated as unknown rather than allergy-free.
                 */

                return true;
            }


            /*
             * STEP C:
             * No database record or no ingredient list:
             * No match can be established, so proceed directly.
             */

            if (
                !record ||
                typeof record.fullIngredients !== "string" ||
                record.fullIngredients.trim() === ""
            ) {

                return true;
            }


            /*
             * STEP D:
             * Compare selected preferences with the ingredient list.
             */

            const matches =
                findMatchingIngredients(
                    selectedPreferences,
                    record.fullIngredients
                );


            /*
             * STEP E:
             * If there are no matches:
             * Add to cart immediately.
             * Do not show an allergy popup.
             */

            if (matches.length === 0) {

                return true;
            }


            /*
             * STEP F:
             * If there is a match:
             * Show the SweetAlert warning.
             */

            return await showAllergyWarning(
                productName,
                matches,
                record.verificationStatus
            );

        } catch (error) {

            console.error(
                "Allergy Checker error:",
                error
            );


            /*
             * For this demo workflow, an internal checking
             * error does not create an allergy popup.
             */

            return true;
        }
    };


    /* ========================================================
       13. PUBLIC HELPER FUNCTIONS
    ======================================================== */

    window.getAllergyPreferences =
        getAllergyPreferences;

    window.getPerfumeIngredientInfo =
        getPerfumeIngredientInfo;


    console.log(
        "Online Perfume Hub: Smart Allergy Checker loaded successfully."
    );

})();
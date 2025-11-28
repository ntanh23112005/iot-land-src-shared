document.addEventListener("DOMContentLoaded", function () {
    console.log("Layout loaded successfully");

    // Xử lý nếu CSS không load được
    setTimeout(function () {
        const allStyles = document.querySelectorAll('link[rel="stylesheet"]');
        let cssLoaded = false;

        allStyles.forEach(style => {
            if (style.sheet && style.sheet.cssRules.length > 0) {
                cssLoaded = true;
            }
        });

        if (!cssLoaded) {
            console.error("CSS failed to load, applying fallback styles");
        }
    }, 1000);
});
document.getElementById("searchBtn")?.addEventListener("click", () => {
    const input = document.querySelector(".header-right input");
    if (input && input.value.trim()) {
        alert(`Вы ищете: ${input.value}`);
    } else {
        alert("Введите текст для поиска");
    }
});

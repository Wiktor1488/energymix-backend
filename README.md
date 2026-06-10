# EV Charging Optimizer & Energy Mix Dashboard 🔋

Nowoczesna aplikacja typu Fullstack (Spring Boot + Vue 3) służąca do monitorowania miksu energetycznego Wielkiej Brytanii w oparciu o oficjalne, otwarte API **National Grid Carbon Intensity**. Aplikacja wspiera kierowców pojazdów elektrycznych (EV), automatycznie wyznaczając najbardziej ekologiczne i zoptymalizowane pod kątem emisji CO2 okno czasowe na ładowanie samochodu.

## 🚀 Główne Funkcjonalności

* **Prezentacja Miksu Energetycznego:** Agregacja i uśrednianie dobowe danych półgodzinnych dla 3 najbliższych dni (dzisiaj, jutro, pojutrze) w formie responsywnych wykresów kołowych.
* **Inteligentny Kalkulator EV:** Algorytm okna przesuwnego (*Sliding Window*), który na podstawie zadeklowanego czasu sesji (1-6h) wyszukuje przedział czasowy o najwyższym udziale czystej energii (OZE + Nuclear).
* **Pełna Reaktywność i Obsługa Błędów:** Intuicyjny interfejs użytkownika z animowanymi stanami ładowania oraz przejrzystą obsługą braku połączenia z API.

---

## 🛠️ Stos Technologiczny (Tech Stack)

### Backend
* **Java 17** / **Spring Boot 3.x**
* **Spring Web** (RestTemplate do komunikacji z zewnętrznym API)
* **JUnit 5** & **Mockito** (Testy jednostkowe logiki biznesowej)

### Frontend
* **Vue 3** 
* **TypeScript** 
* **Tailwind CSS**
* **Chart.js** 
* **Lucide Vue Next**
* **Vitest** & **Vue Test Utilities**

---

Live preview: https://energymix-frontend.onrender.com

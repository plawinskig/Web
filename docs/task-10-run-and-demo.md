# Zadanie 10 (Spring_2) – uruchamianie i prezentacja

Projekt: `lab10-products/` (Spring Boot 4.2, JDK 27, baza H2 zapisana w pliku).

## Uruchamianie

1. W VS Code kliknij przycisk **▶ Lab10** na pasku stanu (zadanie „lab10: run”). Albo w terminalu:
   ```bash
   cd lab10-products
   JAVA_HOME=~/.jdks/jdk-27.0.1.1+4 ./mvnw spring-boot:run
   ```
2. Aplikacja jest gotowa, gdy w logu pojawi się `Started ProductsApplication`. Otwórz http://localhost:8080.
3. Zatrzymanie: Ctrl+C w terminalu.

Warto wiedzieć:
- Lab9 i lab10 działają na tym samym porcie 8080, więc nie uruchamiaj obu naraz.
- Baza to plik `lab10-products/data/products.mv.db` (poza gitem). Przy pierwszym starcie aplikacja wpisuje do niej dane z PDF.
- **Reset do danych startowych:** zatrzymaj aplikację, usuń katalog `lab10-products/data/` i uruchom ją ponownie.
- Testy: `JAVA_HOME=~/.jdks/jdk-27.0.1.1+4 ./mvnw test` (16 testów). Testy mają własną bazę w pamięci i nie ruszają danych z `data/`.

## Prezentacja krok po kroku

Przed prezentacją zresetuj bazę i uruchom aplikację. Wtedy numery Id podane niżej będą się zgadzać.

1. **Tabela produktów.** Otwórz http://localhost:8080 (przekierowuje na `/products`).
   Pokaż kolumny jak w PDF: Id, Nazwa produktu, Waga [kg], Cena [pln], Kategoria, Akcja. Layout i menu pochodzą z lab9; menu ma teraz też linki do kategorii.
2. **Tabela kategorii.** Kliknij w menu „Tabela kategorii”.
   Widać Pieczywo K1, Nabiał K2 i Mięso K3 oraz przyciski Dodaj kategorię, Edycja, Usuwanie.
3. **Dodanie kategorii.** Kliknij „Dodaj kategorię”, wpisz Nazwa `Napoje`, Kod `K4`, kliknij Dodaj.
   Kategoria pojawia się z Id 4. Id nadaje baza, dlatego w formularzu nie ma pola Id.
4. **Dodanie produktu.** Kliknij „Dodaj produkt” i uzupełnij: `Sok`, waga `1`, cena `4.50`, indeks `1003`.
   - Kliknij Dodaj, zanim wybierzesz kategorię: przeglądarka nie wyśle formularza, bo kategoria jest wymagana.
   - Wybierz z listy `Napoje` i kliknij Dodaj. Lista jest czytana z tabeli kategorii, dlatego jest na niej nowa kategoria.
   - Dodaj jeszcze `Woda` (waga `1.5`, cena `2`, indeks `1004`, kategoria `Napoje`). Przyda się w kroku 9.
5. **Szczegóły.** Przy Soku kliknij „Szczegóły”: widać wszystkie atrybuty, także Indeks i Kategorię.
6. **Edycja produktu.** Przy Soku kliknij „Edycja”: na liście zaznaczona jest jego obecna kategoria. Zmień cenę na `3.99` i kliknij Zapisz. Nowa cena jest w tabeli.
7. **Edycja kategorii.** W tabeli kategorii przy Napojach kliknij „Edycja”, zmień nazwę na `Napoje zimne` i kliknij Zapisz. Wróć do tabeli produktów: Sok i Woda mają już nową nazwę kategorii.
   Powiedz: produkt nie przechowuje nazwy kategorii, tylko jej Id (klucz obcy `CATEGORY_ID`). To jest relacja 1:N. W lab9 kategoria była zwykłym tekstem.
8. **Dane są w bazie.** Zatrzymaj aplikację, uruchom ją ponownie i odśwież stronę: wszystkie zmiany zostały.
9. **Usunięcie kategorii razem z produktami.** W tabeli kategorii przy „Napoje zimne” kliknij „Usuwanie”. W tabeli produktów nie ma już Soku i Wody, a Chleb i Masło zostały.
   Powiedz: w `Category.java` jest `@OneToMany(mappedBy = "category", cascade = CascadeType.REMOVE)`. Hibernate najpierw usuwa produkty tej kategorii, potem samą kategorię. Bez tego baza nie pozwoliłaby usunąć kategorii, bo produkty wskazują na nią kluczem obcym.
10. **Usunięcie produktu.** Przy Maśle kliknij „Usuwanie”: produkt znika z tabeli.
11. **Tabele w bazie (konsola H2).** Otwórz http://localhost:8080/h2-console i wpisz: JDBC URL `jdbc:h2:file:./data/products`, User Name `sa`, hasło puste. Kliknij Connect.
    - Po lewej są tabele `CATEGORY` i `PRODUCT`; w `PRODUCT` jest kolumna `CATEGORY_ID`.
    - Uruchom zapytanie:
      ```sql
      SELECT p.id, p.name, c.name AS category
      FROM product p JOIN category c ON p.category_id = c.id;
      ```
    - JDBC URL przepisz dokładnie. Przy literówce H2 utworzy nową, pustą bazę.
12. **Testy (opcjonalnie).** Uruchom `./mvnw test`: 16 zaliczonych testów, m.in. `deletingCategoryAlsoDeletesItsProductsButNotOthers` dla usuwania kategorii z produktami.

## Gdzie co jest w kodzie

Kod jest w `lab10-products/src/main/`:
- `java/.../Product.java`, `Category.java`: encje (tabele) i relacja `@ManyToOne` / `@OneToMany`.
- `java/.../ProductRepository.java`, `CategoryRepository.java`: dostęp do bazy (Spring Data JPA).
- `java/.../ProductController.java`, `CategoryController.java`: obsługa przycisków CRUD.
- `java/.../SampleDataLoader.java`: dane startowe, wpisywane tylko do pustej bazy.
- `resources/templates/product/`, `category/`: widoki; `fragments/`: layout i menu.
- `resources/application.properties`: adres bazy H2 i włączenie konsoli.

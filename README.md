# Lunchbox

Lunchbox is an ITBA Web Application Projects course project that connects local cooks with customers. Customers can browse chefs and dishes by neighborhood, place orders, and follow their status. Chefs can publish dishes, configure payment methods, and manage incoming orders. The interface is available in English and Spanish.

## Browsing on mobile

<img src="docs/browse.png" width="300" alt="Lunchbox dish listing with filters, price in pesos and available portions">

The production React build is shown with a synthetic dish and a photo bundled with the project. The [dish list](frontend/src/components/Product/DishList.js) formats prices in Argentine pesos and shows remaining stock.

To run the frontend checks separately, use Node.js 24 from the repository root.

```sh
cd frontend
npm ci
npm run build
npm run test:run
```

## What happens when a chef rejects a receipt?

A customer uploads proof of payment. If the chef rejects it, the order must stay open for a new receipt. The [order persistence tests](persistence/src/test/java/ar/edu/itba/paw/persistence/OrderDaoJpaTest.java) reload the order after clearing the JPA cache and check three things.

- The status remains `PENDING_PAYMENT`.
- The order is still unpaid.
- The rejected image is no longer attached to the order.

I worked on the shopping cart, API localization, and persistence tests. To exercise the data layer with JDK 21 and Maven, run the following from the repository root.

```sh
mvn -pl persistence -am test
```

This builds the required modules and uses an in-memory HSQLDB database. It skips the React build and does not require a PostgreSQL server. PostgreSQL-specific behavior still needs a deployment check.

## Architecture

```mermaid
flowchart LR
    Browser["React single-page app"] -->|HTTP and JSON| API["Jersey REST resources"]
    API --> Services["Spring services"]
    Services --> Data["Persistence module"]
    Data --> DB[("PostgreSQL")]
```

The React app calls the Jersey API with Axios. REST resources pass requests to Spring services that implement rules for users, dishes, and orders. The persistence module handles database access. The `interfaces` and `models` modules define shared contracts and domain objects.

| Module | Stack and responsibility |
| --- | --- |
| [frontend](frontend/) | React 18, JavaScript, Webpack, Axios, and i18next. Contains the customer and chef interfaces. |
| [webapp](webapp/) | Java 21, Jersey 2, Spring 5, and Spring Security. Exposes the REST API and serves the built React app. |
| [services](services/), [interfaces](interfaces/), and [models](models/) | Business rules, service and data-access contracts, and domain objects. |
| [persistence](persistence/) | PostgreSQL with JPA and Hibernate. Contains the [database schema](persistence/src/main/resources/sql/schema.sql). |

## Build and packaging

Run `mvn clean package` from the repository root with Java 21 and Maven. The Maven build compiles the backend and bundles the React assets under `/app` inside the WAR. Configure the PostgreSQL connection and set `PAW_DB_PASSWORD` in the server environment before deploying the WAR.

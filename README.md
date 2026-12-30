# Spring GraphQL

상품과 상품평을 관리하는 Spring Boot 4.2.1 애플리케이션입니다.
Spring for GraphQL 2.1.1과 GraphQL Java 26.2의 버전은 Spring Boot가 관리합니다.

## 실행

JDK 21을 설치하고 `JAVA_HOME`을 해당 JDK로 지정합니다. Gradle은 프로젝트의 Wrapper를 사용합니다.

```sh
./gradlew test
./gradlew bootRun
```

서버가 시작되면 `/graphiql`에서 다음 쿼리를 실행하거나 `/graphql`에 POST로 요청합니다.

```graphql
query {
  products {
    productCode
    productName
    price
    reviews { reviewCode content score }
  }
}
```

단건 조회인 `productByCode(productCode: 1)`에서도 `reviews`를 선택할 수 있습니다.
상품평은 `reviewCode` 오름차순이며, 상품평이 없는 상품은 빈 배열을 반환합니다.

Spring for GraphQL은 `@BatchMapping`으로 `Product.reviews`에 요청별 DataLoader를 등록합니다.
위 쿼리는 상품 목록을 한 번 조회하고, 상품 코드를 모아 `IN` 조건으로 상품평을 한 번 조회합니다.
`reviews`를 생략하면 상품평 쿼리는 실행되지 않습니다.
`./gradlew test --tests '*ProductReviewQueryCountTest'`로 SQL 실행 횟수를 검증할 수 있습니다.

상품평만 조회하려면 `reviewByProductCode(productCode: 1)`을 사용합니다.
`deleteReview`는 상품평 코드로 한 건만 삭제하고,
`deleteProduct`는 해당 상품의 상품평도 함께 삭제합니다.

## 개발 데이터

시작할 때마다 H2 인메모리 DB에 상품과 상품평을 각각 8개씩 넣습니다.
`/h2-console`에서는 시작 로그의 `Database available at`에 표시되는 JDBC URL을 사용합니다.
앱을 종료하면 데이터가 사라집니다.

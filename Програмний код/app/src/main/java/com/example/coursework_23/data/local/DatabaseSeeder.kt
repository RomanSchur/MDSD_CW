package com.example.coursework_23.data.local

import com.example.coursework_23.data.local.entity.AddressEntity
import com.example.coursework_23.data.local.entity.DishEntity
import com.example.coursework_23.data.local.entity.OrderEntity
import com.example.coursework_23.data.local.entity.OrderItemEntity
import com.example.coursework_23.domain.OrderStatus

object DatabaseSeeder {

    suspend fun seedIfEmpty(db: AppDatabase) {
        val dishDao = db.dishDao()
        val addressDao = db.addressDao()
        val orderDao = db.orderDao()
        val now = System.currentTimeMillis()

        if (dishDao.countDishes() == 0) {
            dishDao.insertAll(
                listOf(
                    DishEntity(
                        name = "Піца Маргарита",
                        category = "Піца",
                        restaurantName = "Італійський Дворик",
                        description = "Томатний соус із пелаті, моцарела фьор ді латте, свіжий базилік та оливкова олія",
                        priceUah = 245.0,
                        weightGrams = 480,
                        prepTimeMin = 22,
                        calories = 890,
                        isFavorite = true,
                        updatedAt = now
                    ),
                    DishEntity(
                        name = "Піца Чотири Сири",
                        category = "Піца",
                        restaurantName = "Італійський Дворик",
                        description = "Вершковий соус, моцарела, горгонзола, пармезан та ніжний ементаль",
                        priceUah = 295.0,
                        weightGrams = 510,
                        prepTimeMin = 24,
                        calories = 1040,
                        isFavorite = false,
                        updatedAt = now
                    ),
                    DishEntity(
                        name = "Піца Пепероні Пікантна",
                        category = "Піца",
                        restaurantName = "Пекарня Неаполь",
                        description = "Хрусткі слайси пепероні, томатна основа, моцарела та орегано",
                        priceUah = 275.0,
                        weightGrams = 500,
                        prepTimeMin = 20,
                        calories = 980,
                        isFavorite = true,
                        updatedAt = now
                    ),
                    DishEntity(
                        name = "Бургер Подвійний Чеддер",
                        category = "Бургери",
                        restaurantName = "Гриль Хаус",
                        description = "Дві яловичі котлети на вогні, подвійний чеддер, мариновані огірки, соус барбекю",
                        priceUah = 265.0,
                        weightGrams = 380,
                        prepTimeMin = 18,
                        calories = 840,
                        isFavorite = true,
                        updatedAt = now
                    ),
                    DishEntity(
                        name = "Бургер Хрустка Курка",
                        category = "Бургери",
                        restaurantName = "Гриль Хаус",
                        description = "Філе в панко, салат айсберг, томати, медово-гірчичний соус у булочці бріош",
                        priceUah = 215.0,
                        weightGrams = 340,
                        prepTimeMin = 16,
                        calories = 710,
                        isFavorite = false,
                        updatedAt = now
                    ),
                    DishEntity(
                        name = "Рол Філадельфія Класик",
                        category = "Суші",
                        restaurantName = "Суші Самурай",
                        description = "Свіжий лосось, крем-сир, огірок, рис преміум та соєвий соус",
                        priceUah = 320.0,
                        weightGrams = 290,
                        prepTimeMin = 20,
                        calories = 590,
                        isFavorite = true,
                        updatedAt = now
                    ),
                    DishEntity(
                        name = "Рол Дракон із Вугором",
                        category = "Суші",
                        restaurantName = "Суші Самурай",
                        description = "Копчений вугор, авокадо, крем-сир, соус унагі та кунжут",
                        priceUah = 355.0,
                        weightGrams = 300,
                        prepTimeMin = 22,
                        calories = 640,
                        isFavorite = false,
                        updatedAt = now
                    ),
                    DishEntity(
                        name = "Салат Цезар із Куркою",
                        category = "Салати",
                        restaurantName = "Грін Бістро",
                        description = "Куряче філе гриль, ромен, пармезан, чері, хрусткі крутони та фірмовий соус",
                        priceUah = 195.0,
                        weightGrams = 280,
                        prepTimeMin = 12,
                        calories = 460,
                        isFavorite = false,
                        updatedAt = now
                    ),
                    DishEntity(
                        name = "Боул із Лососем та Авокадо",
                        category = "Салати",
                        restaurantName = "Грін Бістро",
                        description = "Слабосолений лосось, кіноа, авокадо, боби едамаме, огірок та кунжутна заправка",
                        priceUah = 285.0,
                        weightGrams = 330,
                        prepTimeMin = 14,
                        calories = 540,
                        isFavorite = false,
                        updatedAt = now
                    ),
                    DishEntity(
                        name = "Лимонад Манго-Маракуя",
                        category = "Напої",
                        restaurantName = "Грін Бістро",
                        description = "Домашній освіжаючий лимонад на основі натурального пюре манго та маракуї",
                        priceUah = 95.0,
                        weightGrams = 400,
                        prepTimeMin = 5,
                        calories = 140,
                        isFavorite = false,
                        updatedAt = now
                    ),
                    DishEntity(
                        name = "Тірамісу Класичний",
                        category = "Десерти",
                        restaurantName = "Італійський Дворик",
                        description = "Печиво савоярді в еспресо, ніжний крем маскарпоне та натуральне какао",
                        priceUah = 165.0,
                        weightGrams = 180,
                        prepTimeMin = 8,
                        calories = 420,
                        isFavorite = false,
                        updatedAt = now
                    ),
                    DishEntity(
                        name = "Чізкейк Баскський",
                        category = "Десерти",
                        restaurantName = "Пекарня Неаполь",
                        description = "Карамелізована скоринка та ніжна вершкова середина з ягідним соусом",
                        priceUah = 175.0,
                        weightGrams = 190,
                        prepTimeMin = 8,
                        calories = 450,
                        isFavorite = false,
                        updatedAt = now
                    )
                )
            )
        }

        if (addressDao.countAddresses() == 0) {
            val homeId = addressDao.insertAddress(
                AddressEntity(
                    label = "Дім",
                    streetAddress = "вул. Політехнічна, 14",
                    apartment = "42",
                    entrance = "2",
                    comment = "Код домофону 42К",
                    isDefault = true,
                    updatedAt = now
                )
            )
            addressDao.insertAddress(
                AddressEntity(
                    label = "Навчання",
                    streetAddress = "просп. Берестейський, 37",
                    apartment = "корп. 18",
                    entrance = "1",
                    comment = "Зателефонувати біля головного входу",
                    isDefault = false,
                    updatedAt = now
                )
            )

            if (orderDao.countOrders() == 0) {
                orderDao.createOrderWithItems(
                    order = OrderEntity(
                        addressId = homeId,
                        deliveryAddressText = "вул. Політехнічна, 14, кв. 42, під'їзд 2",
                        status = OrderStatus.DELIVERED.code,
                        promoCode = "SMAK10",
                        subtotalUah = 565.0,
                        discountUah = 56.5,
                        deliveryFeeUah = 0.0,
                        totalUah = 508.5,
                        estimatedMinutes = 40,
                        createdAt = now - 86_400_000L,
                        updatedAt = now - 82_800_000L
                    ),
                    items = listOf(
                        OrderItemEntity(
                            orderId = 0L,
                            dishId = 1L,
                            dishName = "Піца Маргарита",
                            unitPriceUah = 245.0,
                            quantity = 1
                        ),
                        OrderItemEntity(
                            orderId = 0L,
                            dishId = 6L,
                            dishName = "Рол Філадельфія Класик",
                            unitPriceUah = 320.0,
                            quantity = 1
                        )
                    )
                )
                orderDao.createOrderWithItems(
                    order = OrderEntity(
                        addressId = homeId,
                        deliveryAddressText = "вул. Політехнічна, 14, кв. 42, під'їзд 2",
                        status = OrderStatus.PREPARING.code,
                        promoCode = null,
                        subtotalUah = 360.0,
                        discountUah = 0.0,
                        deliveryFeeUah = 65.0,
                        totalUah = 425.0,
                        estimatedMinutes = 36,
                        createdAt = now - 900_000L,
                        updatedAt = now - 300_000L
                    ),
                    items = listOf(
                        OrderItemEntity(
                            orderId = 0L,
                            dishId = 4L,
                            dishName = "Бургер Подвійний Чеддер",
                            unitPriceUah = 265.0,
                            quantity = 1
                        ),
                        OrderItemEntity(
                            orderId = 0L,
                            dishId = 10L,
                            dishName = "Лимонад Манго-Маракуя",
                            unitPriceUah = 95.0,
                            quantity = 1
                        )
                    )
                )
            }
        }
    }
}

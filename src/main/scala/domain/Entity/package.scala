package domain

import java.time.ZonedDateTime

package object Entity {
  case class Customer(id: Long, email: String, created: ZonedDateTime)
  case class Order(id: Long, orderDate: ZonedDateTime, customerId: Long, amountIncludingTax: Int)
}

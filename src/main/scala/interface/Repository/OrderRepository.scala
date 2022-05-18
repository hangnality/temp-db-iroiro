package interface.Repository

import domain.Entity.Order
import scalikejdbc._

import scala.concurrent.{ExecutionContext, Future}

object Orders extends SQLSyntaxSupport[Order] {
  def apply(o: ResultName[Order])(implicit rs: WrappedResultSet): Order =
    Order(
      id                 = rs.get(o.id),
      orderDate          = rs.get(o.orderDate),
      customerId         = rs.get(o.customerId),
      amountIncludingTax = rs.get(o.amountIncludingTax)
    )
}

class OrderRepository(connectionPool: ConnectionPool) {
  def find()(implicit ctx: ExecutionContext): Future[List[Order]] = Future {
    val o = Orders.syntax("o")
    using(DB(connectionPool.borrow())) { db =>
      db readOnly { implicit session =>
        withSQL {
          select.from(Orders as o)
        }.map(Orders(o.resultName)(_)).list.apply()
      }
    }
  }
}

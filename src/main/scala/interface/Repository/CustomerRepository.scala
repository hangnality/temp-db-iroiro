package interface.Repository

import domain.Entity.Customer
import scalikejdbc._

import scala.concurrent.{ExecutionContext, Future}

object Customers extends SQLSyntaxSupport[Customer] {
  def apply(c: ResultName[Customer])(implicit rs: WrappedResultSet): Customer =
    Customer(
      id      = rs.get(c.id),
      email   = rs.get(c.email),
      created = rs.get(c.created)
    )
}

class CustomerRepository(connectionPool: ConnectionPool) {
  def find()(implicit ctx: ExecutionContext): Future[List[Customer]] = Future {
    val c = Customers.syntax("c")
    using(DB(connectionPool.borrow())) { db =>
      db readOnly { implicit session =>
        withSQL {
          select.from(Customers as c)
        }.map(Customers(c.resultName)(_)).list.apply()
      }
    }
  }

  def store(e: Customer)(implicit ctx: ExecutionContext): Future[Int] = Future {
    val c = Customers.column
    using(DB(connectionPool.borrow())) { db =>
      db localTx { implicit session =>
        withSQL {
          insert.into(Customers).columns(c.email, c.created).values(e.email, e.created)
        }.update.apply()
      }
    }
  }
}

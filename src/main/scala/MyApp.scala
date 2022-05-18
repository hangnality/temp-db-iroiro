import interface.Repository.{CustomerRepository, OrderRepository}
import domain.Entity.Customer
import scalikejdbc._

import java.time.{ZoneId, ZonedDateTime}
import scala.concurrent.{ExecutionContext, Future}
import scala.util.{Failure, Success, Try}

object MyApp {
  case class DBConfig(host: String, port: Int, dbName: String, user: String, password: String)

  def main(args: Array[String]): Unit = {
    val dbConfig = DBConfig(
      host     = "127.0.0.1",
      port     = 43306,
      dbName   = "table_name",
      user     = "admin",
      password = "admin")

    Class.forName("com.mysql.cj.jdbc.Driver")
    ConnectionPool.singleton(
      s"jdbc:mysql://${dbConfig.host}:${dbConfig.port}/${dbConfig.dbName}?characterEncoding=utf8&serverTimezone=Asia/Tokyo",
      dbConfig.user,
      dbConfig.password)

    val connectionPool = ConnectionPool.get()

    val customerRepository = new CustomerRepository(connectionPool)
    val orderRepository = new OrderRepository(connectionPool)

    import scala.concurrent.ExecutionContext.Implicits.global

    Try(
      using(DB(connectionPool.borrow())) { db =>
        db localTx { implicit session =>
          sql"""|create table if not exists `customers_second` (
                |  `id` bigint not null auto_increment,
                |  `email` varchar(80) default null,
                |  `created` timestamp not null default current_timestamp,
                |  primary key (`id`)
                |)""".stripMargin
            .execute
            .apply()
        }
      }
    ) foreach { if (_) println("aaa") else println("bbb") }

    val zid = ZoneId.of("Asia/Tokyo")
    customerRepository
      .store(Customer(0, "csv01@importer.local", ZonedDateTime.now(zid)))
      .onComplete {
        case Success(i) => println(i)
        case Failure(e) => e.printStackTrace()
      }

    val futureCustomers = customerRepository.find()
    val futureOrders = orderRepository.find()
    futureCustomers foreach { _.foreach(println) }
    futureOrders foreach { _.foreach(println) }

    Thread.sleep(1000)
  }
}

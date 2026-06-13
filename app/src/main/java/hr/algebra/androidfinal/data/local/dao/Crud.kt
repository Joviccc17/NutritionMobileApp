package hr.algebra.androidfinal.data.local.dao

interface Crud<T> {
    fun insert(item: T): Long
    fun update(item: T): Int
    fun delete(id: Long): Int
    fun getById(id: Long): T?
    fun getAll(): List<T>
}

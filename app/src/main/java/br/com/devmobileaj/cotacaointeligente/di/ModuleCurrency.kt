package br.com.devmobileaj.cotacaointeligente.di

import android.content.Context
import androidx.room3.Room
import br.com.devmobileaj.cotacaointeligente.data.local.CurrencyDao
import br.com.devmobileaj.cotacaointeligente.data.local.Database
import br.com.devmobileaj.cotacaointeligente.data.repository.CurrencyRepositoryImpl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent

@InstallIn(SingletonComponent::class)
@Module
object ModuleCurrency {

    @Provides
    fun provideDatabase(@ApplicationContext context: Context): Database {
           return Room.databaseBuilder(
                  context,
                  Database::class.java,
                  "currency.db"
           ).build()
    }

    @Provides
    fun provideCurrencyDao(database: Database): CurrencyDao {
            return database.currencyDao()
    }

    @Provides
    fun provideCurrencyRepository(currencyDao: CurrencyDao): CurrencyRepositoryImpl {
        return CurrencyRepositoryImpl(currencyDao)
    }

}
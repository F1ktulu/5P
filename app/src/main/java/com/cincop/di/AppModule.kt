package com.cincop.di
import android.content.Context; import androidx.room.Room; import com.cincop.data.AppDb; import com.cincop.repo.Repo
import dagger.Module; import dagger.Provides; import dagger.hilt.InstallIn; import dagger.hilt.android.qualifiers.ApplicationContext; import dagger.hilt.components.SingletonComponent; import javax.inject.Singleton
@Module @InstallIn(SingletonComponent::class) object AppModule{
  @Provides @Singleton fun db(@ApplicationContext ctx: Context)= Room.databaseBuilder(ctx, AppDb::class.java, "5plocal.db").build()
  @Provides @Singleton fun repo(db:AppDb, @ApplicationContext ctx: Context)= Repo(db, ctx)
}
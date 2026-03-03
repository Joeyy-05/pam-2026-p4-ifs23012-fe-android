package org.delcom.pam_p4_ifs23012.module

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import org.delcom.pam_p4_ifs23012.network.headsets.service.HeadsetAppContainer
import org.delcom.pam_p4_ifs23012.network.headsets.service.IHeadsetAppContainer
import org.delcom.pam_p4_ifs23012.network.headsets.service.IHeadsetRepository

@Module
@InstallIn(SingletonComponent::class)
object HeadsetModule {
    @Provides
    fun provideHeadsetContainer(): IHeadsetAppContainer {
        return HeadsetAppContainer()
    }

    @Provides
    fun provideHeadsetRepository(container: IHeadsetAppContainer): IHeadsetRepository {
        return container.headsetRepository
    }
}
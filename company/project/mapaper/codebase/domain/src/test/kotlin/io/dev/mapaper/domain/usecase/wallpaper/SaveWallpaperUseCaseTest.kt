package io.dev.mapaper.domain.usecase.wallpaper

import io.dev.mapaper.domain.model.FilterType
import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.repository.WallpaperRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test

class SaveWallpaperUseCaseTest {

    private val repository: WallpaperRepository = mockk(relaxed = true)
    private val useCase = SaveWallpaperUseCase(repository)

    @Test
    fun `invoke delegates parameters to repository save`() = runTest {
        val bytes = byteArrayOf(1, 2, 3)

        useCase(bytes, "CL-001", FilterType.VIVID)

        coVerify(exactly = 1) { repository.save(bytes, "CL-001", FilterType.VIVID) }
    }

    @Test
    fun `invoke returns Success when repository save succeeds`() = runTest {
        val bytes = byteArrayOf(1, 2, 3)
        coEvery { repository.save(any(), any(), any()) } returns WallpaperResult.Success()

        val result = useCase(bytes, "CL-001", FilterType.ORIGINAL)

        assertInstanceOf(WallpaperResult.Success::class.java, result)
    }

    @Test
    fun `invoke returns Failure when repository save fails`() = runTest {
        val bytes = byteArrayOf(1, 2, 3)
        coEvery { repository.save(any(), any(), any()) } returns WallpaperResult.Failure("disk full")

        val result = useCase(bytes, "CL-001", FilterType.MONO)

        assertEquals(WallpaperResult.Failure("disk full"), result)
    }
}

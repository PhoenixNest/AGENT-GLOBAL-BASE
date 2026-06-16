package io.dev.mapaper.domain.usecase.wallpaper

import io.dev.mapaper.domain.model.WallpaperResult
import io.dev.mapaper.domain.model.WallpaperTarget
import io.dev.mapaper.domain.repository.WallpaperRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertInstanceOf
import org.junit.jupiter.api.Test

class SetWallpaperUseCaseTest {

    private val repository: WallpaperRepository = mockk(relaxed = true)
    private val useCase = SetWallpaperUseCase(repository)

    @Test
    fun `invoke delegates parameters to repository set`() = runTest {
        val bytes = byteArrayOf(1, 2, 3)

        useCase(bytes, WallpaperTarget.HOME)

        coVerify(exactly = 1) { repository.set(bytes, WallpaperTarget.HOME) }
    }

    @Test
    fun `invoke returns Success when repository set succeeds`() = runTest {
        val bytes = byteArrayOf(4, 5, 6)
        coEvery { repository.set(any(), any()) } returns WallpaperResult.Success()

        val result = useCase(bytes, WallpaperTarget.BOTH)

        assertInstanceOf(WallpaperResult.Success::class.java, result)
    }

    @Test
    fun `invoke returns Failure when repository set fails`() = runTest {
        val bytes = byteArrayOf(7, 8, 9)
        coEvery { repository.set(any(), any()) } returns WallpaperResult.Failure("permission denied")

        val result = useCase(bytes, WallpaperTarget.LOCK)

        assertEquals(WallpaperResult.Failure("permission denied"), result)
    }
}

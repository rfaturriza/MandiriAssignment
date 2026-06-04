package com.rizz.mandiri.assignment.features.movie.data.model.response

import com.google.gson.Gson
import org.junit.Assert.assertTrue
import org.junit.Test

class ReviewMovieResponseTest {

    @Test
    fun `parses decimal review rating`() {
        val json = """
            {
              "id": 1,
              "page": 1,
              "results": [
                {
                  "author": "Test",
                  "author_details": {
                    "name": "Test User",
                    "username": "tester",
                    "avatar_path": null,
                    "rating": 9.5
                  },
                  "content": "Great movie",
                  "created_at": "2026-06-04T00:00:00.000Z",
                  "id": "review-1",
                  "updated_at": "2026-06-04T00:00:00.000Z",
                  "url": "https://example.com"
                }
              ],
              "total_pages": 1,
              "total_results": 1
            }
        """.trimIndent()

        val response = Gson().fromJson(json, ReviewMovieResponse::class.java)

        assertTrue(response.results.first().authorDetails?.rating == 9.5)
    }
}

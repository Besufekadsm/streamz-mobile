package com.streamz.local

import java.io.InputStream
import java.util.UUID

data class M3UStream(
    val title: String,
    val url: String,
    val logoUrl: String? = null,
    val groupTitle: String? = null,
    val language: String? = null,
    val country: String? = null,
    val tvgId: String? = null,
    val tvgName: String? = null
)

class M3UParser {
    
    fun parseM3U(content: String): List<M3UStream> {
        val lines = content.split("\n").map { it.trim() }.filter { it.isNotEmpty() }
        val streams = mutableListOf<M3UStream>()
        var currentStream: MutableMap<String, String?> = mutableMapOf()
        
        for (line in lines) {
            // Skip comments and empty lines
            if (line.startsWith("#") && !line.startsWith("#EXTINF")) {
                continue
            }
            
            // Parse EXTINF line (contains channel info)
            if (line.startsWith("#EXTINF:")) {
                // Extract title from EXTINF line
                val titleMatch = Regex(",(.+)$").find(line)
                if (titleMatch != null) {
                    currentStream["title"] = titleMatch.groupValues[1].trim()
                }
                
                // Extract additional attributes
                val tvgIdMatch = Regex("tvg-id=\"([^\"]+)\"").find(line)
                if (tvgIdMatch != null) {
                    currentStream["tvgId"] = tvgIdMatch.groupValues[1]
                }
                
                val tvgNameMatch = Regex("tvg-name=\"([^\"]+)\"").find(line)
                if (tvgNameMatch != null) {
                    currentStream["tvgName"] = tvgNameMatch.groupValues[1]
                }
                
                val tvgLogoMatch = Regex("tvg-logo=\"([^\"]+)\"").find(line)
                if (tvgLogoMatch != null) {
                    currentStream["logoUrl"] = tvgLogoMatch.groupValues[1]
                }
                
                val groupTitleMatch = Regex("group-title=\"([^\"]+)\"").find(line)
                if (groupTitleMatch != null) {
                    currentStream["groupTitle"] = groupTitleMatch.groupValues[1]
                }
                
                val languageMatch = Regex("tvg-language=\"([^\"]+)\"").find(line)
                if (languageMatch != null) {
                    currentStream["language"] = languageMatch.groupValues[1]
                }
                
                val countryMatch = Regex("tvg-country=\"([^\"]+)\"").find(line)
                if (countryMatch != null) {
                    currentStream["country"] = countryMatch.groupValues[1]
                }
            } else if (line.startsWith("http")) {
                // This is a stream URL
                currentStream["url"] = line.trim()
                
                // If we have both title and URL, add the stream
                val title = currentStream["title"]
                val url = currentStream["url"]
                
                if (!title.isNullOrEmpty() && !url.isNullOrEmpty()) {
                    streams.add(
                        M3UStream(
                            title = title,
                            url = url,
                            logoUrl = currentStream["logoUrl"],
                            groupTitle = currentStream["groupTitle"],
                            language = currentStream["language"],
                            country = currentStream["country"],
                            tvgId = currentStream["tvgId"],
                            tvgName = currentStream["tvgName"]
                        )
                    )
                }
                
                // Reset for next stream
                currentStream.clear()
            }
        }
        
        return streams
    }
    
    fun parseM3UFromInputStream(inputStream: InputStream): List<M3UStream> {
        val content = inputStream.bufferedReader().use { it.readText() }
        return parseM3U(content)
    }
    
    fun validateM3U(content: String): Pair<Boolean, String?> {
        if (content.trim().isEmpty()) {
            return Pair(false, "Empty file")
        }
        
        val lines = content.split("\n")
        var hasStreams = false
        
        for (line in lines) {
            val trimmed = line.trim()
            if (trimmed.startsWith("http")) {
                hasStreams = true
                break
            }
        }
        
        if (!hasStreams) {
            return Pair(false, "No stream URLs found")
        }
        
        return Pair(true, null)
    }
}

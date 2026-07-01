<template>
  <div class="movies-page">
    <div class="container">
      <div class="page-header fade-up-1">
        <h1 class="page-title">ALL MOVIES <span class="accent">MOVIES</span></h1>
        <RouterLink v-if="auth.isAdmin || auth.isDeveloper" to="/movies/add" class="btn btn-primary">+ Add Movie</RouterLink>
      </div>

      <MovieFilters class="fade-up-2" @filter="handleFilter" />

      <div v-if="movieStore.loading" class="loading-spinner">
        <div class="spinner"></div>
      </div>
      <div v-else-if="movieStore.error" class="alert alert-error">
        {{ movieStore.error }}
      </div>

      <template v-else>
        <p class="results-count fade-up">
          {{ filteredMovies.length }} movie{{ filteredMovies.length !== 1 ? 's' : '' }} found
        </p>
        <div v-if="filteredMovies.length" class="movies-grid">
          <MovieCard
              v-for="(movie, i) in filteredMovies"
              :key="movie.id"
              :movie="movie"
              :style="{ animationDelay: `${i * 0.05}s` }"
              class="fade-up"
          />
        </div>
        <div v-else class="empty-state">
          <p>No movies found matching your filters.</p>
        </div>
      </template>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useAuthStore } from '@/stores/authStore'
import { useMovieStore } from '@/stores/movieStore'
import MovieCard from '@/components/movies/MovieCard.vue'
import MovieFilters from '@/components/movies/MovieFilters.vue'

const auth = useAuthStore()
const movieStore = useMovieStore()
const activeFilters = ref({ keyword: '', city: '', genre: '', month: '' })

const CYR_TO_LAT = {
  'а':'a', 'б':'b', 'в':'v', 'г':'g', 'д':'d', 'ѓ':'gj',
  'е':'e', 'ж':'zh', 'з':'z', 'ѕ':'dz', 'и':'i', 'ј':'j',
  'к':'k', 'л':'l', 'љ':'lj', 'м':'m', 'н':'n', 'њ':'nj',
  'о':'o', 'п':'p', 'р':'r', 'с':'s', 'т':'t', 'ќ':'kj',
  'у':'u', 'ф':'f', 'х':'h', 'ц':'c', 'ч':'ch', 'џ':'dzh', 'ш':'sh'
}

const LAT_TO_CYR = {
  'gj':'ѓ', 'zh':'ж', 'dz':'ѕ', 'lj':'љ', 'nj':'њ',
  'kj':'ќ', 'ch':'ч', 'sh':'ш', 'dzh':'џ',
  'a':'а', 'b':'б', 'v':'в', 'g':'г', 'd':'д',
  'e':'е', 'z':'з', 'i':'и', 'j':'ј', 'k':'к',
  'l':'л', 'm':'м', 'n':'н', 'o':'о', 'p':'п',
  'r':'р', 's':'с', 't':'т', 'u':'у', 'f':'ф',
  'h':'х', 'c':'ц'
}

function cyrToLat(text) {
  return text.toLowerCase().split('').map(c => CYR_TO_LAT[c] || c).join('')
}

function latToCyr(text) {
  let result = text.toLowerCase()
  result = result.replace(/dzh/g, 'џ')
  result = result.replace(/gj/g,  'ѓ')
  result = result.replace(/zh/g,  'ж')
  result = result.replace(/dz/g,  'ѕ')
  result = result.replace(/lj/g,  'љ')
  result = result.replace(/nj/g,  'њ')
  result = result.replace(/kj/g,  'ќ')
  result = result.replace(/ch/g,  'ч')
  result = result.replace(/sh/g,  'ш')
  result = result.split('').map(c => LAT_TO_CYR[c] || c).join('')
  return result
}

function normalize(text) {
  if (!text) return { lat: '', cyr: '' }
  const lower = text.toLowerCase()
  return {
    lat: cyrToLat(lower),
    cyr: latToCyr(lower)
  }
}

function matchesQuery(fieldValue, query) {
  if (!fieldValue || !query) return false
  const field = normalize(fieldValue)
  const q     = normalize(query)
  return field.lat.includes(q.lat) || field.cyr.includes(q.cyr)
}

const filteredMovies = computed(() => {
  let list = movieStore.movies
  const { keyword, city, genre, month } = activeFilters.value

  if (keyword) {
    list = list.filter(m =>
        matchesQuery(m.title, keyword) ||
        matchesQuery(m.description, keyword) ||
        matchesQuery(m.location, keyword)
    )
  }

  if (city) {
    list = list.filter(m => matchesQuery(m.city, city))
  }

  if (genre) {
    list = list.filter(m => matchesQuery(m.genre, genre))
  }

  if (month) {
    list = list.filter(m => {
      if (m.next_show_date) {
        return m.next_show_date.split('.')[1] === month
      }
      if (m.dateStart) {
        const d = m.dateStart
        if (d.includes('.')) return d.split('.')[1] === month
        if (d.includes('-')) return d.split('-')[1] === month
      }
      return false
    })
  }

  return list
})

function handleFilter(filters) {
  activeFilters.value = filters
}

onMounted(() => movieStore.fetchAll())
</script>

<style scoped>
.movies-page { padding: 3rem 0 5rem; }
.page-header {
  display: flex;
  align-items: flex-end;
  justify-content: space-between;
  margin-bottom: 2rem;
  gap: 1rem;
  flex-wrap: wrap;
}
.accent { color: var(--accent); }
.results-count { font-size: 0.85rem; color: var(--text-muted); margin-bottom: 1.5rem; }
.movies-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 1.5rem;
}
</style>
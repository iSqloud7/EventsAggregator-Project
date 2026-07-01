<template>
  <div class="form-page">
    <div class="container">
      <div class="form-header fade-up-1">
        <RouterLink to="/movies" class="back-link">← Back to Movies</RouterLink>
        <h1 class="page-title">
          {{ isEdit ? 'EDIT' : 'ADD' }} <span class="accent">MOVIE</span>
        </h1>
      </div>
      <div class="form-card fade-up-2">
        <div v-if="loading" class="loading-spinner">
          <div class="spinner"></div>
        </div>
        <MovieForm
            v-else
            :initial-data="movieStore.currentMovie"
            :movie-id="isEdit ? route.params.id : null"
        />
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { useMovieStore } from '@/stores/movieStore'
import MovieForm from '@/components/movies/MovieForm.vue'

const route = useRoute()
const movieStore = useMovieStore()
const isEdit = computed(() => !!route.params.id)
const loading = computed(() => movieStore.loading)

onMounted(() => {
  if (isEdit.value) {
    movieStore.fetchById(route.params.id)
  } else {
    movieStore.clearCurrentMovie()
  }
})
</script>

<style scoped>
.form-page { padding: 3rem 0 5rem; }
.form-header { margin-bottom: 2rem; }
.back-link {
  font-size: 0.85rem;
  color: var(--text-muted);
  transition: color var(--transition);
  display: inline-block;
  margin-bottom: 1rem;
}
.back-link:hover { color: var(--accent); }
.accent { color: var(--accent); }
.form-card {
  background: var(--bg-card);
  border: 1px solid var(--border);
  border-radius: 16px;
  padding: 2rem;
  max-width: 700px;
}
</style>
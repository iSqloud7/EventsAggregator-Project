<template>
  <form class="movie-form" @submit.prevent="handleSubmit">
    <div class="alert alert-error" v-if="error">{{ error }}</div>

    <div class="form-row">
      <div class="form-group">
        <label>Title *</label>
        <input v-model="form.title" type="text" placeholder="movie_title" required />
      </div>
      <div class="form-group">
        <label>City</label>
        <input v-model="form.city" type="text" placeholder="movie_city" />
      </div>
    </div>

    <div class="form-row">
      <div class="form-group">
        <label>Genre</label>
        <input v-model="form.genre" type="text" placeholder="movie_genre" />
      </div>
      <div class="form-group">
        <label>Duration</label>
        <input v-model="form.duration" type="text" placeholder="e.g. 120 min" />
      </div>
    </div>

    <div class="form-row">
      <div class="form-group">
        <label>Date</label>
        <input v-model="form.next_show_date" type="text" placeholder="YYYY-MM-DD" />
      </div>
      <div class="form-group">
        <label>Time</label>
        <input v-model="form.timeStart" type="text" placeholder="HH:MM" />
      </div>
      <div class="form-group">
        <label>Price</label>
        <input v-model="form.price" type="text" placeholder="movie_price" />
      </div>
    </div>

    <div class="form-group">
      <label>Location</label>
      <input v-model="form.location" type="text" placeholder="movie_location" />
    </div>

    <div class="form-group">
      <label>Image URL</label>
      <input v-model="form.image" type="url" placeholder="https://..." />
    </div>

    <div class="form-group">
      <label>Description</label>
      <textarea v-model="form.description" placeholder="movie_description" rows="4" />
    </div>

    <div class="form-actions">
      <RouterLink to="/movies" class="btn btn-ghost">Cancel</RouterLink>
      <button type="submit" class="btn btn-primary" :disabled="loading">
        {{ loading ? 'Saving...' : isEdit ? 'Update Movie' : 'Create Movie' }}
      </button>
    </div>
  </form>
</template>

<script setup>
import { reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useMovieStore } from '@/stores/movieStore'

const props = defineProps({
  initialData: { type: Object, default: null },
  movieId:     { type: [Number, String], default: null }
})

const router = useRouter()
const movieStore = useMovieStore()
const loading = computed(() => movieStore.loading)
const error   = computed(() => movieStore.error)
const isEdit  = computed(() => !!props.movieId)

const form = reactive({
  title:          props.initialData?.title          || '',
  city:           props.initialData?.city           || '',
  genre:          props.initialData?.genre          || '',
  duration:       props.initialData?.duration       || '',
  location:       props.initialData?.location       || '',
  next_show_date: props.initialData?.next_show_date || '',
  timeStart:      props.initialData?.timeStart      || '',
  price:          props.initialData?.price          || '',
  image:          props.initialData?.image          || '',
  description:    props.initialData?.description    || ''
})

async function handleSubmit() {
  const result = isEdit.value
      ? await movieStore.updateMovie(props.movieId, { ...form })
      : await movieStore.createMovie({ ...form })
  if (result) router.back()
}
</script>

<style scoped>
.movie-form { display: flex; flex-direction: column; gap: 0.25rem; }
.form-row {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(180px, 1fr));
  gap: 0 1rem;
}
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 0.75rem;
  margin-top: 1rem;
  padding-top: 1.25rem;
  border-top: 1px solid var(--border);
}
</style>
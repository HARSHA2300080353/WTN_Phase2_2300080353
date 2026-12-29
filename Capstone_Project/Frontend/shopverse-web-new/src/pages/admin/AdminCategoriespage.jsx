import { useEffect, useState } from 'react'

import {
  Layers,
  Plus,
  Search,
  Pencil,
  Trash2,
  RefreshCw,
  X
} from 'lucide-react'

import { toast } from 'sonner'

import {
  getAdminCategories,
  createCategory,
  updateCategory,
  deleteCategory
} from '../../api/adminApi'

import { getErrorMessage } from '../../api/client'

import './AdminManagement.css'

const emptyForm = {
  name: '',
  description: ''
}

export default function AdminCategoriesPage() {

  const [categories, setCategories] = useState([])

  const [search, setSearch] = useState('')

  const [loading, setLoading] = useState(true)

  const [saving, setSaving] = useState(false)

  const [error, setError] = useState('')

  const [formError, setFormError] = useState('')

  const [showForm, setShowForm] = useState(false)

  const [editingId, setEditingId] = useState(null)

  const [form, setForm] = useState(emptyForm)

  const [revision, setRevision] = useState(0)

  useEffect(() => {

    let active = true

    async function loadCategories() {

      setLoading(true)
      setError('')

      try {

        const data = await getAdminCategories()

        if (!active) return

        if (!Array.isArray(data)) {

          throw new Error('Invalid category response')
        }

        setCategories(data)

      } catch (err) {

        if (active) {

          setError(getErrorMessage(err))
        }

      } finally {

        if (active) {

          setLoading(false)
        }
      }
    }

    loadCategories()

    return () => {
      active = false
    }

  }, [revision])

  function refreshCategories() {

    setRevision(value => value + 1)
  }

  function openCreateForm() {

    setEditingId(null)

    setForm({ ...emptyForm })

    setFormError('')

    setShowForm(true)
  }

  function openEditForm(category) {

    setEditingId(category.id)

    setForm({
      name: category.name || '',
      description: category.description || ''
    })

    setFormError('')

    setShowForm(true)
  }

  function closeForm() {

    if (saving) return

    setShowForm(false)

    setEditingId(null)

    setForm({ ...emptyForm })

    setFormError('')
  }

  function updateField(event) {

    const { name, value } = event.target

    setForm(previous => ({
      ...previous,
      [name]: value
    }))
  }

  async function handleSubmit(event) {

    event.preventDefault()

    if (saving) return

    setFormError('')

    if (!form.name.trim()) {

      setFormError('Category name is required.')

      return
    }

    const request = {
      name: form.name.trim(),
      description: form.description.trim()
    }

    setSaving(true)

    try {

      if (editingId !== null) {

        await updateCategory(editingId, request)

        toast.success('Category updated successfully')

      } else {

        await createCategory(request)

        toast.success('Category created successfully')
      }

      setShowForm(false)

      setEditingId(null)

      setForm({ ...emptyForm })

      refreshCategories()

    } catch (err) {

      setFormError(getErrorMessage(err))

    } finally {

      setSaving(false)
    }
  }

  async function handleDelete(category) {

    if (saving) return

    const confirmed = window.confirm(
      `Delete category "${category.name}"?`
    )

    if (!confirmed) return

    setSaving(true)

    try {

      await deleteCategory(category.id)

      toast.success('Category deleted successfully')

      refreshCategories()

    } catch (err) {

      toast.error(getErrorMessage(err))

    } finally {

      setSaving(false)
    }
  }

  const keyword = search.trim().toLowerCase()

  const filteredCategories = categories.filter(category =>

    `${category.name || ''} ${category.description || ''}`
      .toLowerCase()
      .includes(keyword)

  )

  return (

    <div className="sv-management-page">

      <div className="sv-management-heading">

        <div>

          <h1>Category management</h1>

          <p>
            Organize and manage your product categories.
          </p>

        </div>

        <button
          className="sv-management-primary"
          onClick={openCreateForm}
          disabled={saving}
        >

          <Plus size={19} />

          Add category

        </button>

      </div>

      <div className="sv-management-summary">

        <div className="sv-management-summary-icon">

          <Layers size={25} />

        </div>

        <div>

          <p>Total categories</p>

          <h2>
            {loading
              ? '...'
              : error
                ? '—'
                : categories.length}
          </h2>

        </div>

      </div>

      {showForm && (

        <section className="sv-management-panel">

          <div className="sv-management-panel-heading">

            <h2>
              {editingId !== null
                ? 'Edit category'
                : 'Create new category'}
            </h2>

            <button
              type="button"
              className="sv-management-icon-button"
              onClick={closeForm}
              disabled={saving}
              aria-label="Close form"
            >

              <X size={20} />

            </button>

          </div>

          <form
            className="sv-management-form"
            onSubmit={handleSubmit}
          >

            <div className="sv-management-field">

              <label htmlFor="categoryName">
                Category name
              </label>

              <input
                id="categoryName"
                name="name"
                value={form.name}
                onChange={updateField}
                placeholder="Enter category name"
                disabled={saving}
                required
              />

            </div>

            <div className="sv-management-field">

              <label htmlFor="categoryDescription">
                Description
              </label>

              <textarea
                id="categoryDescription"
                name="description"
                value={form.description}
                onChange={updateField}
                placeholder="Enter category description"
                disabled={saving}
                rows={4}
              />

            </div>

            {formError && (

              <div className="sv-management-error">
                {formError}
              </div>

            )}

            <div className="sv-management-form-actions">

              <button
                type="button"
                className="sv-management-secondary"
                onClick={closeForm}
                disabled={saving}
              >
                Cancel
              </button>

              <button
                type="submit"
                className="sv-management-primary"
                disabled={saving}
              >

                {saving
                  ? 'Saving...'
                  : editingId !== null
                    ? 'Save changes'
                    : 'Create category'}

              </button>

            </div>

          </form>

        </section>

      )}

      <section className="sv-management-panel">

        <div className="sv-management-toolbar">

          <div className="sv-management-search">

            <Search size={19} />

            <input
              value={search}
              onChange={event =>
                setSearch(event.target.value)
              }
              placeholder="Search categories..."
              aria-label="Search categories"
            />

          </div>

          <button
            type="button"
            className="sv-management-secondary"
            onClick={refreshCategories}
            disabled={loading || saving}
          >

            <RefreshCw size={17} />

            Refresh

          </button>

        </div>

        {loading ? (

          <div className="sv-management-empty">

            Loading categories...

          </div>

        ) : error ? (

          <div className="sv-management-error">

            <p>{error}</p>

            <button
              className="sv-management-secondary"
              onClick={refreshCategories}
            >
              Try again
            </button>

          </div>

        ) : filteredCategories.length === 0 ? (

          <div className="sv-management-empty">

            <Layers size={35} />

            <h3>No categories found</h3>

            <p>
              {keyword
                ? 'Try a different search.'
                : 'Create your first category.'}
            </p>

          </div>

        ) : (

          <div className="sv-management-table-wrapper">

            <table className="sv-management-table">

              <thead>

                <tr>
                  <th>ID</th>
                  <th>Category name</th>
                  <th>Description</th>
                  <th>Actions</th>
                </tr>

              </thead>

              <tbody>

                {filteredCategories.map(category => (

                  <tr key={category.id}>

                    <td>#{category.id}</td>

                    <td>
                      <strong>{category.name}</strong>
                    </td>

                    <td>
                      {category.description || '—'}
                    </td>

                    <td>

                      <div className="sv-management-row-actions">

                        <button
                          className="sv-management-edit"
                          onClick={() =>
                            openEditForm(category)
                          }
                          disabled={saving}
                        >

                          <Pencil size={15} />

                          Edit

                        </button>

                        <button
                          className="sv-management-delete"
                          onClick={() =>
                            handleDelete(category)
                          }
                          disabled={saving || showForm}
                        >

                          <Trash2 size={15} />

                          Delete

                        </button>

                      </div>

                    </td>

                  </tr>

                ))}

              </tbody>

            </table>

          </div>

        )}

        {!loading && !error && (

          <p className="sv-management-total">

            Showing {filteredCategories.length} of
            {' '}{categories.length} categories

          </p>

        )}

      </section>

    </div>
  )
}
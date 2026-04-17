<template>
  <div class="rich-text-editor">
    <div class="editor-toolbar">
      <el-button-group>
        <el-button size="small" @click="execCommand('bold')" title="加粗">
          <strong>B</strong>
        </el-button>
        <el-button size="small" @click="execCommand('italic')" title="斜体">
          <em>I</em>
        </el-button>
        <el-button size="small" @click="execCommand('underline')" title="下划线">
          <u>U</u>
        </el-button>
        <el-button size="small" @click="execCommand('strikeThrough')" title="删除线">
          <s>S</s>
        </el-button>
      </el-button-group>

      <el-divider direction="vertical" />

      <el-button-group>
        <el-button size="small" @click="execCommand('formatBlock', '<h1>')" title="标题1">H1</el-button>
        <el-button size="small" @click="execCommand('formatBlock', '<h2>')" title="标题2">H2</el-button>
        <el-button size="small" @click="execCommand('formatBlock', '<h3>')" title="标题3">H3</el-button>
        <el-button size="small" @click="execCommand('formatBlock', '<p>')" title="正文">P</el-button>
      </el-button-group>

      <el-divider direction="vertical" />

      <el-button-group>
        <el-button size="small" @click="execCommand('justifyLeft')" title="左对齐">
          <el-icon><AlignLeft /></el-icon>
        </el-button>
        <el-button size="small" @click="execCommand('justifyCenter')" title="居中">
          <el-icon><AlignCenter /></el-icon>
        </el-button>
        <el-button size="small" @click="execCommand('justifyRight')" title="右对齐">
          <el-icon><AlignRight /></el-icon>
        </el-button>
      </el-button-group>

      <el-divider direction="vertical" />

      <el-button-group>
        <el-button size="small" @click="execCommand('insertOrderedList')" title="有序列表">
          <el-icon><Sort /></el-icon>
        </el-button>
        <el-button size="small" @click="execCommand('insertUnorderedList')" title="无序列表">
          <el-icon><List /></el-icon>
        </el-button>
      </el-button-group>

      <el-divider direction="vertical" />

      <el-button-group>
        <el-button size="small" @click="insertLink" title="插入链接">
          <el-icon><Link /></el-icon>
        </el-button>
        <el-button size="small" @click="insertImage" title="插入图片">
          <el-icon><Picture /></el-icon>
        </el-button>
      </el-button-group>

      <el-divider direction="vertical" />

      <el-button-group>
        <el-button size="small" @click="execCommand('undo')" title="撤销">
          <el-icon><RefreshLeft /></el-icon>
        </el-button>
        <el-button size="small" @click="execCommand('redo')" title="重做">
          <el-icon><RefreshRight /></el-icon>
        </el-button>
      </el-button-group>
    </div>

    <div
      ref="editorRef"
      class="editor-content"
      contenteditable="true"
      :placeholder="placeholder"
      @input="handleInput"
      @blur="handleBlur"
    ></div>

    <!-- 插入链接弹窗 -->
    <el-dialog v-model="linkDialogVisible" title="插入链接" width="400px" append-to-body>
      <el-form label-width="60px">
        <el-form-item label="链接">
          <el-input v-model="linkUrl" placeholder="请输入链接地址" />
        </el-form-item>
        <el-form-item label="文本">
          <el-input v-model="linkText" placeholder="请输入显示文本" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="linkDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmLink">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue'
import {
  AlignLeft, AlignCenter, AlignRight, Sort, List,
  Link, Picture, RefreshLeft, RefreshRight,
} from '@element-plus/icons-vue'

const props = withDefaults(defineProps<{
  modelValue?: string
  placeholder?: string
  height?: string
}>(), {
  modelValue: '',
  placeholder: '请输入内容...',
  height: '300px',
})

const emit = defineEmits<{
  (e: 'update:modelValue', value: string): void
  (e: 'change', value: string): void
}>()

const editorRef = ref<HTMLElement>()
const linkDialogVisible = ref(false)
const linkUrl = ref('')
const linkText = ref('')

onMounted(() => {
  if (editorRef.value && props.modelValue) {
    editorRef.value.innerHTML = props.modelValue
  }
})

watch(() => props.modelValue, (val) => {
  if (editorRef.value && editorRef.value.innerHTML !== val) {
    editorRef.value.innerHTML = val
  }
})

function execCommand(command: string, value?: string) {
  document.execCommand(command, false, value)
  editorRef.value?.focus()
}

function handleInput() {
  const html = editorRef.value?.innerHTML || ''
  emit('update:modelValue', html)
  emit('change', html)
}

function handleBlur() {
  const html = editorRef.value?.innerHTML || ''
  emit('update:modelValue', html)
}

function insertLink() {
  linkUrl.value = ''
  linkText.value = ''
  linkDialogVisible.value = true
}

function confirmLink() {
  if (linkUrl.value) {
    const html = `<a href="${linkUrl.value}" target="_blank">${linkText.value || linkUrl.value}</a>`
    document.execCommand('insertHTML', false, html)
  }
  linkDialogVisible.value = false
}

function insertImage() {
  const url = prompt('请输入图片地址:')
  if (url) {
    document.execCommand('insertImage', false, url)
  }
}
</script>

<style scoped lang="scss">
.rich-text-editor {
  border: 1px solid $border-color;
  border-radius: $border-radius-md;
  overflow: hidden;
}

.editor-toolbar {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 4px;
  padding: 8px 12px;
  background-color: #fafafa;
  border-bottom: 1px solid $border-color;
}

.editor-content {
  min-height: v-bind(height);
  max-height: 500px;
  overflow-y: auto;
  padding: 12px 16px;
  font-size: $font-size-base;
  line-height: 1.8;
  color: $text-color;
  outline: none;

  &:empty::before {
    content: attr(placeholder);
    color: $secondary-text-color;
    pointer-events: none;
  }

  :deep(img) {
    max-width: 100%;
    height: auto;
  }

  :deep(a) {
    color: $primary-color;
  }
}
</style>

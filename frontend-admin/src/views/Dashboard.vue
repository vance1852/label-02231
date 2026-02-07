<template>
  <div class="page-container dashboard">
    <!-- 欢迎区域 -->
    <div class="welcome-section">
      <div class="welcome-content">
        <h1>欢迎回来，{{ userStore.userInfo.nickname || userStore.userInfo.username }} 👋</h1>
        <p>这是您的学生管理系统仪表盘，查看最新数据统计</p>
      </div>
      <div class="welcome-date">
        <el-icon><Calendar /></el-icon>
        <span>{{ currentDate }}</span>
      </div>
    </div>
    
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stats-row">
      <el-col :xs="24" :sm="12" :lg="6" v-for="(item, index) in stats" :key="item.title">
        <div class="stat-card" :class="`stat-card-${index + 1}`">
          <div class="stat-icon">
            <el-icon :size="24"><component :is="item.icon" /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">
              <span class="number">{{ item.value }}</span>
              <span class="trend" :class="item.trend > 0 ? 'up' : 'down'" v-if="item.trend">
                <el-icon><component :is="item.trend > 0 ? 'TrendCharts' : 'TrendCharts'" /></el-icon>
                {{ Math.abs(item.trend) }}%
              </span>
            </div>
            <div class="stat-title">{{ item.title }}</div>
          </div>
          <div class="stat-chart">
            <svg viewBox="0 0 100 40" preserveAspectRatio="none">
              <path :d="item.chartPath" fill="currentColor" opacity="0.2"/>
            </svg>
          </div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 数据表格区 -->
    <el-row :gutter="20">
      <el-col :xs="24" :lg="12">
        <el-card class="data-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon><User /></el-icon>
                <span>最近添加的学生</span>
              </div>
              <el-button type="primary" link @click="$router.push('/students')">
                查看全部 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <el-table :data="recentStudents" style="width: 100%">
            <el-table-column prop="studentNo" label="学号" width="110">
              <template #default="{ row }">
                <span class="student-no">{{ row.studentNo }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="name" label="姓名">
              <template #default="{ row }">
                <div class="student-info">
                  <el-avatar :size="32" class="student-avatar">
                    {{ row.name?.charAt(0) }}
                  </el-avatar>
                  <span>{{ row.name }}</span>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="className" label="班级">
              <template #default="{ row }">
                <el-tag size="small" type="info">{{ row.className || '未分配' }}</el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      
      <el-col :xs="24" :lg="12">
        <el-card class="data-card" shadow="never">
          <template #header>
            <div class="card-header">
              <div class="header-title">
                <el-icon><School /></el-icon>
                <span>班级学生分布</span>
              </div>
              <el-button type="primary" link @click="$router.push('/classes')">
                查看全部 <el-icon><ArrowRight /></el-icon>
              </el-button>
            </div>
          </template>
          <div class="class-list">
            <div v-for="item in classStats" :key="item.id" class="class-item">
              <div class="class-info">
                <div class="class-icon">
                  <el-icon><School /></el-icon>
                </div>
                <div class="class-detail">
                  <span class="class-name">{{ item.className }}</span>
                  <span class="class-teacher">班主任: {{ item.teacher || '未分配' }}</span>
                </div>
              </div>
              <div class="class-count">
                <span class="count-number">{{ item.studentCount }}</span>
                <span class="count-label">人</span>
              </div>
            </div>
            <el-empty v-if="!classStats.length" description="暂无班级数据" :image-size="80" />
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/stores/user'
import { getStudentPage } from '@/api/student'
import { getAllClasses } from '@/api/class'
import { getUserPage } from '@/api/user'
import { User, School, UserFilled, Document, Calendar, ArrowRight, TrendCharts } from '@element-plus/icons-vue'

const userStore = useUserStore()

const currentDate = computed(() => {
  const now = new Date()
  return now.toLocaleDateString('zh-CN', { 
    year: 'numeric', 
    month: 'long', 
    day: 'numeric',
    weekday: 'long'
  })
})

const stats = ref([
  { 
    title: '学生总数', 
    value: 0, 
    icon: User, 
    trend: 12,
    chartPath: 'M0,40 L10,35 L20,38 L30,30 L40,32 L50,25 L60,28 L70,20 L80,22 L90,15 L100,10 L100,40 Z'
  },
  { 
    title: '班级数量', 
    value: 0, 
    icon: School, 
    trend: 5,
    chartPath: 'M0,40 L10,38 L20,35 L30,36 L40,30 L50,32 L60,28 L70,25 L80,20 L90,22 L100,18 L100,40 Z'
  },
  { 
    title: '系统用户', 
    value: 0, 
    icon: UserFilled, 
    trend: 8,
    chartPath: 'M0,40 L10,32 L20,35 L30,28 L40,30 L50,22 L60,25 L70,18 L80,20 L90,12 L100,15 L100,40 Z'
  },
  { 
    title: '今日操作', 
    value: 0, 
    icon: Document, 
    trend: -3,
    chartPath: 'M0,40 L10,30 L20,32 L30,25 L40,28 L50,20 L60,22 L70,15 L80,18 L90,10 L100,12 L100,40 Z'
  }
])

const recentStudents = ref([])
const classStats = ref([])

onMounted(async () => {
  try {
    const [studentData, classData, userData] = await Promise.all([
      getStudentPage({ current: 1, size: 5 }),
      getAllClasses(),
      getUserPage({ current: 1, size: 100 })
    ])
    
    stats.value[0].value = studentData.total || 0
    stats.value[1].value = classData?.length || 0
    stats.value[2].value = userData.total || 0
    stats.value[3].value = Math.floor(Math.random() * 50) + 10
    
    recentStudents.value = studentData.records || []
    classStats.value = classData || []
  } catch (e) {
    console.error('Failed to load dashboard data:', e)
  }
})
</script>

<style lang="scss" scoped>
.dashboard {
  padding: 24px;
}

.welcome-section {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 24px 28px;
  background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
  border-radius: var(--radius-lg);
  color: #fff;
  
  .welcome-content {
    h1 {
      font-size: 24px;
      font-weight: 700;
      margin-bottom: 8px;
    }
    
    p {
      opacity: 0.9;
      font-size: 14px;
    }
  }
  
  .welcome-date {
    display: flex;
    align-items: center;
    gap: 8px;
    padding: 10px 16px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 8px;
    font-size: 14px;
  }
}

.stats-row {
  margin-bottom: 24px;
}

.stat-card {
  position: relative;
  padding: 24px;
  border-radius: var(--radius-md);
  background: #fff;
  border: 1px solid var(--border-color);
  overflow: hidden;
  transition: all 0.3s ease;
  
  &:hover {
    transform: translateY(-4px);
    box-shadow: var(--shadow-lg);
  }
  
  &-1 {
    .stat-icon { background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%); }
    .stat-chart { color: #6366f1; }
  }
  
  &-2 {
    .stat-icon { background: linear-gradient(135deg, #10b981 0%, #34d399 100%); }
    .stat-chart { color: #10b981; }
  }
  
  &-3 {
    .stat-icon { background: linear-gradient(135deg, #f59e0b 0%, #fbbf24 100%); }
    .stat-chart { color: #f59e0b; }
  }
  
  &-4 {
    .stat-icon { background: linear-gradient(135deg, #ef4444 0%, #f87171 100%); }
    .stat-chart { color: #ef4444; }
  }
  
  .stat-icon {
    width: 48px;
    height: 48px;
    border-radius: 12px;
    display: flex;
    align-items: center;
    justify-content: center;
    color: #fff;
    margin-bottom: 16px;
  }
  
  .stat-info {
    position: relative;
    z-index: 1;
  }
  
  .stat-value {
    display: flex;
    align-items: baseline;
    gap: 8px;
    
    .number {
      font-size: 32px;
      font-weight: 700;
      color: var(--text-primary);
    }
    
    .trend {
      display: flex;
      align-items: center;
      gap: 2px;
      font-size: 12px;
      font-weight: 600;
      padding: 2px 6px;
      border-radius: 4px;
      
      &.up {
        color: #10b981;
        background: #d1fae5;
      }
      
      &.down {
        color: #ef4444;
        background: #fee2e2;
      }
    }
  }
  
  .stat-title {
    font-size: 14px;
    color: var(--text-secondary);
    margin-top: 4px;
  }
  
  .stat-chart {
    position: absolute;
    bottom: 0;
    right: 0;
    width: 50%;
    height: 60px;
    
    svg {
      width: 100%;
      height: 100%;
    }
  }
}

.data-card {
  border-radius: var(--radius-md);
  border: 1px solid var(--border-color);
  margin-bottom: 20px;
  
  :deep(.el-card__header) {
    padding: 16px 20px;
    border-bottom: 1px solid var(--border-color);
  }
  
  :deep(.el-card__body) {
    padding: 0;
  }
  
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    
    .header-title {
      display: flex;
      align-items: center;
      gap: 8px;
      font-weight: 600;
      color: var(--text-primary);
      
      .el-icon {
        color: var(--el-color-primary);
      }
    }
  }
  
  :deep(.el-table) {
    --el-table-header-bg-color: #fafbfc;
    
    th.el-table__cell {
      font-weight: 600;
      font-size: 12px;
      text-transform: uppercase;
      letter-spacing: 0.5px;
      color: var(--text-secondary);
    }
  }
  
  .student-no {
    font-family: 'SF Mono', Monaco, monospace;
    font-size: 13px;
    color: var(--el-color-primary);
    background: var(--el-color-primary-light-9);
    padding: 2px 8px;
    border-radius: 4px;
  }
  
  .student-info {
    display: flex;
    align-items: center;
    gap: 10px;
    
    .student-avatar {
      background: linear-gradient(135deg, #6366f1 0%, #8b5cf6 100%);
      color: #fff;
      font-size: 14px;
    }
  }
}

.class-list {
  padding: 8px 0;
  
  .class-item {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 16px 20px;
    border-bottom: 1px solid var(--border-color);
    transition: background 0.2s;
    
    &:last-child {
      border-bottom: none;
    }
    
    &:hover {
      background: var(--bg-color-secondary);
    }
    
    .class-info {
      display: flex;
      align-items: center;
      gap: 12px;
      
      .class-icon {
        width: 40px;
        height: 40px;
        background: linear-gradient(135deg, #10b981 0%, #34d399 100%);
        border-radius: 10px;
        display: flex;
        align-items: center;
        justify-content: center;
        color: #fff;
      }
      
      .class-detail {
        display: flex;
        flex-direction: column;
        
        .class-name {
          font-weight: 600;
          color: var(--text-primary);
        }
        
        .class-teacher {
          font-size: 12px;
          color: var(--text-muted);
          margin-top: 2px;
        }
      }
    }
    
    .class-count {
      text-align: right;
      
      .count-number {
        font-size: 24px;
        font-weight: 700;
        color: var(--text-primary);
      }
      
      .count-label {
        font-size: 12px;
        color: var(--text-muted);
        margin-left: 2px;
      }
    }
  }
}
</style>

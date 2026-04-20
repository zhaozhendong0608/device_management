<template>
  <div class="app-container home-dashboard">
    <!-- 顶部英雄区 -->
    <div class="hero-section">
      <div class="hero-mask"></div>
      <div class="hero-content">
        <h1 class="system-title animated fadeInUp">消防设备巡检管理系统</h1>
        <p class="system-subtitle animated fadeInUp delay-1s">保障生命安全，筑牢防火长城 —— 专业、实时的消防资产全生命周期管理平台</p>
        <div class="hero-actions animated fadeInUp delay-2s">
          <el-button type="danger" round icon="el-icon-plus" @click="$router.push('/equipment/device')">快速录入设备</el-button>
          <el-button type="info" round plain icon="el-icon-document" @click="$router.push('/equipment/record')">查看检定历史</el-button>
        </div>
      </div>
    </div>

    <!-- 指标看板 -->
    <el-row :gutter="20" class="stat-grid">
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card glass-card">
          <div class="stat-icon bg-gradient-blue"><i class="el-icon-monitor"></i></div>
          <div class="stat-info">
            <div class="stat-value text-blue">{{ stats.total }}</div>
            <div class="stat-label">设备总数</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card glass-card border-success">
          <div class="stat-icon bg-gradient-green"><i class="el-icon-circle-check"></i></div>
          <div class="stat-info">
            <div class="stat-value text-green">{{ stats.normal }}</div>
            <div class="stat-label">运行正常</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card glass-card border-warning">
          <div class="stat-icon bg-gradient-orange"><i class="el-icon-warning-outline"></i></div>
          <div class="stat-info">
            <div class="stat-value text-orange">{{ stats.warning }}</div>
            <div class="stat-label">预警设备</div>
          </div>
        </div>
      </el-col>
      <el-col :xs="24" :sm="12" :md="6">
        <div class="stat-card glass-card border-danger">
          <div class="stat-icon bg-gradient-red"><i class="el-icon-circle-close"></i></div>
          <div class="stat-info">
            <div class="stat-value text-red">{{ stats.overdue }}</div>
            <div class="stat-label">待处理逾期</div>
          </div>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="main-content">
      <!-- 左侧：健康度与趋势 -->
      <el-col :xs="24" :lg="16">
        <el-card shadow="hover" class="chart-card">
          <div slot="header" class="card-header">
            <span><i class="el-icon-pie-chart"></i> 设备分布占比</span>
          </div>
          <div class="chart-container" ref="pieChart" style="height: 350px;"></div>
        </el-card>
      </el-col>

      <!-- 右侧：快捷工具与规范 -->
      <el-col :xs="24" :lg="8">
        <el-card shadow="hover" class="info-card">
          <div slot="header" class="card-header">
            <span><i class="el-icon-guide"></i> 安全巡检指南</span>
          </div>
          <div class="info-list">
            <div class="info-item">
              <span class="info-tag tag-red">必读</span>
              <span class="info-text">灭火器每月巡检标准流程指引</span>
            </div>
            <div class="info-item">
              <span class="info-tag tag-blue">规范</span>
              <span class="info-text">消火栓压力测试季度执行手册</span>
            </div>
            <div class="info-item">
              <span class="info-tag tag-orange">提醒</span>
              <span class="info-text">感烟探测器电池更换周期说明</span>
            </div>
          </div>
          <el-divider></el-divider>
          <div class="quick-links">
            <div class="link-item" @click="$router.push('/system/notice')">
              <i class="el-icon-bell text-blue"></i>
              <span>通知公告</span>
            </div>
            <div class="link-item" @click="$router.push('/monitor/job')">
              <i class="el-icon-timer text-green"></i>
              <span>计划任务</span>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import * as echarts from 'echarts';
import { getDeviceStats } from "@/api/equipment/device";

export default {
  name: "Index",
  data() {
    return {
      stats: {
        total: 0,
        normal: 0,
        warning: 0,
        overdue: 0
      },
      chart: null
    };
  },
  created() {
    this.getStats();
  },
  mounted() {
    this.$nextTick(() => {
      this.initChart();
    });
  },
  beforeDestroy() {
    if (this.chart) {
      this.chart.dispose();
      this.chart = null;
    }
  },
  methods: {
    getStats() {
      getDeviceStats().then(response => {
        this.stats = response.data;
        this.updateChart();
      });
    },
    initChart() {
      this.chart = echarts.init(this.$refs.pieChart);
      this.updateChart();
      window.addEventListener('resize', () => {
        this.chart && this.chart.resize();
      });
    },
    updateChart() {
      if (!this.chart) return;
      const option = {
        tooltip: {
          trigger: 'item',
          formatter: '{a} <br/>{b} : {c} ({d}%)'
        },
        legend: {
          left: 'center',
          bottom: '10',
          data: ['正常', '预警', '逾期']
        },
        series: [
          {
            name: '状态分布',
            type: 'pie',
            roseType: 'radius',
            radius: [15, 95],
            center: ['50%', '38%'],
            data: [
              { value: this.stats.normal, name: '正常' },
              { value: this.stats.warning, name: '预警' },
              { value: this.stats.overdue, name: '逾期' }
            ],
            animationEasing: 'cubicInOut',
            animationDuration: 2600
          }
        ]
      };
      this.chart.setOption(option);
    }
  }
};
</script>

<style lang="scss" scoped>
.home-dashboard {
  background-color: #f0f2f5;
  padding: 20px;
  min-height: 100vh;
}

.hero-section {
  position: relative;
  height: 260px;
  background: linear-gradient(135deg, #1e3c72 0%, #2a5298 100%);
  border-radius: 12px;
  margin-bottom: 25px;
  display: flex;
  align-items: center;
  padding: 0 50px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0,0,0,0.15);

  .hero-mask {
    position: absolute;
    top: 0; left: 0; width: 100%; height: 100%;
    background-image: radial-gradient(circle at 20% 50%, rgba(255,255,255,0.1) 0%, transparent 50%);
  }

  .hero-content {
    position: relative;
    z-index: 1;
    color: #fff;

    .system-title {
      font-size: 36px;
      font-weight: 800;
      margin-bottom: 15px;
      letter-spacing: 2px;
    }

    .system-subtitle {
      font-size: 16px;
      opacity: 0.9;
      margin-bottom: 30px;
      max-width: 600px;
      line-height: 1.6;
    }
  }
}

.stat-grid {
  margin-bottom: 25px;

  .stat-card {
    height: 100px;
    background: #fff;
    border-radius: 12px;
    display: flex;
    align-items: center;
    padding: 0 25px;
    transition: all 0.3s;
    box-shadow: 0 2px 12px rgba(0,0,0,0.05);

    &:hover {
      transform: translateY(-5px);
      box-shadow: 0 8px 24px rgba(0,0,0,0.1);
    }

    .stat-icon {
      width: 54px;
      height: 54px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;
      font-size: 26px;
      color: #fff;
      margin-right: 20px;
    }

    .stat-info {
      .stat-value {
        font-size: 24px;
        font-weight: bold;
        line-height: 1;
        margin-bottom: 8px;
      }
      .stat-label {
        font-size: 14px;
        color: #909399;
      }
    }
  }
}

.bg-gradient-blue { background: linear-gradient(135deg, #409eff, #70b9ff); }
.bg-gradient-green { background: linear-gradient(135deg, #67c23a, #95d475); }
.bg-gradient-orange { background: linear-gradient(135deg, #e6a23c, #f3d19e); }
.bg-gradient-red { background: linear-gradient(135deg, #f56c6c, #fab6b6); }

.chart-card, .info-card {
  border-radius: 12px;
  height: 480px;

  .card-header {
    font-weight: bold;
    font-size: 16px;
    display: flex;
    align-items: center;
    i { margin-right: 8px; color: #409eff; }
  }
}

.info-list {
  .info-item {
    padding: 12px 0;
    display: flex;
    align-items: center;
    border-bottom: 1px dashed #ebeef5;

    &:last-child { border-bottom: none; }

    .info-tag {
      padding: 2px 8px;
      border-radius: 4px;
      font-size: 11px;
      margin-right: 12px;
      font-weight: bold;
    }
    .tag-red { background: #fee; color: #f56c6c; }
    .tag-blue { background: #eef; color: #409eff; }
    .tag-orange { background: #fffaeb; color: #e6a23c; }

    .info-text {
      font-size: 14px;
      color: #606266;
      cursor: pointer;
      &:hover { color: #409eff; }
    }
  }
}

.quick-links {
  display: flex;
  justify-content: space-around;
  padding-top: 20px;

  .link-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    cursor: pointer;
    transition: color 0.2s;

    &:hover { color: #409eff; }

    i { font-size: 28px; margin-bottom: 10px; }
    span { font-size: 13px; font-weight: 500; }
  }
}

.animated { animation-duration: 0.8s; animation-fill-mode: both; }
@keyframes fadeInUp {
  from { opacity: 0; transform: translate3d(0, 40px, 0); }
  to { opacity: 1; transform: translate3d(0, 0, 0); }
}
.fadeInUp { animation-name: fadeInUp; }
.delay-1s { animation-delay: 0.2s; }
.delay-2s { animation-delay: 0.4s; }

.text-blue { color: #409eff; }
.text-green { color: #67c23a; }
.text-orange { color: #e6a23c; }
.text-red { color: #f56c6c; }
</style>

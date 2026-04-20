<template>
  <div class="app-container">
    <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="88px">
      <el-form-item label="实验室名称" prop="labName">
        <el-input
          v-model="queryParams.labName"
          placeholder="请输入实验室名称"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="负责人" prop="leader">
        <el-input
          v-model="queryParams.leader"
          placeholder="请输入负责人"
          clearable
          @keyup.enter.native="handleQuery"
        />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-select v-model="queryParams.status" placeholder="实验室状态" clearable>
          <el-option label="正常" value="0" />
          <el-option label="停用" value="1" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
        <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-row :gutter="10" class="mb8 toolbar-row">
      <div class="left-btns">
        <el-button
          type="primary"
          plain
          icon="el-icon-plus"
          size="mini"
          @click="handleAdd"
          v-hasPermi="['equipment:lab:add']"
        ><span class="hidden-xs">新增</span></el-button>
        <el-button
          type="success"
          plain
          icon="el-icon-edit"
          size="mini"
          :disabled="single"
          @click="handleUpdate"
          v-hasPermi="['equipment:lab:edit']"
        ><span class="hidden-xs">修改</span></el-button>
        <el-button
          type="danger"
          plain
          icon="el-icon-delete"
          size="mini"
          :disabled="multiple"
          @click="handleDelete"
          v-hasPermi="['equipment:lab:remove']"
        ><span class="hidden-xs">删除</span></el-button>
        <el-button
          type="warning"
          plain
          icon="el-icon-download"
          size="mini"
          @click="handleExport"
          v-hasPermi="['equipment:lab:export']"
        ><span class="hidden-xs">导出</span></el-button>
      </div>
      
      <div class="right-toggle">
        <el-radio-group v-model="viewMode" size="mini" class="mode-toggle">
          <el-radio-button label="card"><i class="el-icon-menu"></i> <span class="hidden-xs">看板</span></el-radio-button>
          <el-radio-button label="table"><i class="el-icon-s-grid"></i> <span class="hidden-xs">表格</span></el-radio-button>
        </el-radio-group>
        <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
      </div>
    </el-row>

    <!-- 卡片看板视图 -->
    <div v-if="viewMode === 'card'" v-loading="loading">
      <el-row :gutter="20" v-if="labList.length > 0">
        <el-col :xs="24" :sm="12" :md="8" :lg="6" v-for="item in labList" :key="item.labId" class="mb20">
          <el-card class="lab-card" shadow="hover" :body-style="{ padding: '0px' }">
            <div class="card-header">
              <div class="header-left">
                <i class="el-icon-office-building"></i>
                <span class="lab-name">{{ item.labName }}</span>
              </div>
              <el-tag :type="item.status === '0' ? 'success' : 'danger'" size="mini" effect="dark">
                {{ item.status === '0' ? '运行中' : '已停用' }}
              </el-tag>
            </div>
            
            <div class="card-body">
              <div class="info-row">
                <span class="label"><i class="el-icon-user"></i> 负责人:</span>
                <span class="value">{{ item.leader || '未设置' }}</span>
              </div>
              <div class="info-row">
                <span class="label"><i class="el-icon-phone-outline"></i> 联系电话:</span>
                <span class="value">{{ item.phone || '-' }}</span>
              </div>
              
              <div class="asset-stats" @click="handleViewDevices(item)">
                <div class="stat-item">
                  <span class="stat-num">{{ item.deviceCount || 0 }}</span>
                  <span class="stat-label">在册设备</span>
                </div>
                <i class="el-icon-arrow-right"></i>
              </div>
            </div>
            
            <div class="card-footer">
              <el-button type="text" icon="el-icon-edit" size="mini" @click="handleUpdate(item)">基本信息</el-button>
              <el-divider direction="vertical"></el-divider>
              <el-button type="text" icon="el-icon-monitor" size="mini" @click="handleViewDevices(item)">资产分布</el-button>
              <el-divider direction="vertical"></el-divider>
              <el-dropdown trigger="click">
                <span class="el-dropdown-link" style="cursor: pointer; font-size: 12px; color: #1890ff;">
                  更多<i class="el-icon-arrow-down el-icon--right"></i>
                </span>
                <el-dropdown-menu slot="dropdown">
                  <el-dropdown-item icon="el-icon-delete" @click.native="handleDelete(item)" style="color: #f5222d;">删除实验室</el-dropdown-item>
                </el-dropdown-menu>
              </el-dropdown>
            </div>
          </el-card>
        </el-col>
      </el-row>
      <el-empty v-else description="暂无实验室数据" />
    </div>

    <!-- 原始表格视图 -->
    <el-table v-if="viewMode === 'table'" v-loading="loading" :data="labList" @selection-change="handleSelectionChange">
      <el-table-column type="selection" width="55" align="center" />
      <el-table-column label="编号" align="center" prop="labId" />
      <el-table-column label="实验室名称" align="center" prop="labName" />
      <el-table-column label="负责人" align="center" prop="leader" />
      <el-table-column label="设备数" align="center" prop="deviceCount">
        <template slot-scope="scope">
          <el-link type="primary" @click="handleViewDevices(scope.row)">{{ scope.row.deviceCount || 0 }} 台</el-link>
        </template>
      </el-table-column>
      <el-table-column label="状态" align="center" prop="status">
        <template slot-scope="scope">
          <el-tag :type="scope.row.status === '0' ? 'success' : 'danger'">
            {{ scope.row.status === '0' ? '正常' : '停用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="备注" align="center" prop="remark" />
      <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
        <template slot-scope="scope">
          <el-button
            size="mini"
            type="text"
            icon="el-icon-edit"
            @click="handleUpdate(scope.row)"
            v-hasPermi="['equipment:lab:edit']"
          >修改</el-button>
          <el-button
            size="mini"
            type="text"
            icon="el-icon-delete"
            @click="handleDelete(scope.row)"
            v-hasPermi="['equipment:lab:remove']"
          >删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <pagination
      v-show="total>0"
      :total="total"
      :page.sync="queryParams.pageNum"
      :limit.sync="queryParams.pageSize"
      @pagination="getList"
    />

    <!-- 添加或修改实验室对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="500px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-form-item label="实验室名称" prop="labName">
          <el-input v-model="form.labName" placeholder="请输入实验室名称" />
        </el-form-item>
        <el-form-item label="负责人" prop="leader">
          <el-input v-model="form.leader" placeholder="请输入负责人" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <el-form-item label="电子邮件" prop="email">
          <el-input v-model="form.email" placeholder="请输入电子邮件" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio label="0">正常</el-radio>
            <el-radio label="1">停用</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" placeholder="请输入内容" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 设备详情抽屉 -->
    <el-drawer
      :title="drawerTitle"
      :visible.sync="drawerOpen"
      size="60%"
      append-to-body
    >
      <div style="padding: 20px;">
        <div style="margin-bottom: 20px; display: flex; justify-content: space-between; align-items: center;">
          <el-tag type="info"><i class="el-icon-info"></i> 以下为该实验室当前归属的硬件设备清单</el-tag>
          <el-button type="primary" size="mini" icon="el-icon-right" @click="goToDeviceLedger">前往台账管理</el-button>
        </div>
        
        <el-table v-loading="drawerLoading" :data="drawerDeviceList" border stripe>
          <el-table-column label="编号" align="center" prop="deviceSn" width="120" />
          <el-table-column label="设备名称" align="center" prop="deviceName" />
          <el-table-column label="型号" align="center" prop="deviceModel" />
          <el-table-column label="分类" align="center" prop="deviceType" />
          <el-table-column label="状态" align="center" prop="status" width="80">
            <template slot-scope="scope">
              <el-tag :type="deviceStatusFormat(scope.row.status)" size="mini">
                {{ deviceStatusLabel(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-drawer>
  </div>
</template>

<script>
import { listLab, getLab, delLab, addLab, updateLab } from "@/api/equipment/lab";
import { listDevice } from "@/api/equipment/device";

export default {
  name: "Lab",
  data() {
    return {
      // 遮罩层
      loading: true,
      // 视图模式: card | table
      viewMode: 'card',
      // 选中数组
      ids: [],
      // 非单个禁用
      single: true,
      // 非多个禁用
      multiple: true,
      // 显示搜索条件
      showSearch: true,
      // 总条数
      total: 0,
      // 实验室表格数据
      labList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 详情抽屉控制
      drawerOpen: false,
      drawerTitle: "",
      drawerLoading: false,
      drawerDeviceList: [],
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        labName: null,
        leader: null,
        status: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        labName: [
          { required: true, message: "实验室名称不能为空", trigger: "blur" }
        ],
      }
    };
  },
  created() {
    this.getList();
  },
  methods: {
    /** 查询实验室列表 */
    getList() {
      this.loading = true;
      listLab(this.queryParams).then(response => {
        this.labList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    /** 查看实验室设备清单 */
    handleViewDevices(row) {
      this.drawerTitle = `【${row.labName}】设备分布全景`;
      this.drawerOpen = true;
      this.drawerLoading = true;
      listDevice({ labId: row.labId, pageSize: 100 }).then(response => {
        this.drawerDeviceList = response.rows;
        this.drawerLoading = false;
      });
    },
    /** 跳转到台账页并自动过滤 */
    goToDeviceLedger() {
      const activeLabId = this.drawerDeviceList.length > 0 ? this.drawerDeviceList[0].labId : null;
      this.$router.push({
        path: '/equipment/device',
        query: { labId: activeLabId }
      });
    },
    // 设备状态格式化
    deviceStatusFormat(status) {
      const map = { '0': 'success', '1': 'warning', '2': 'danger', '3': 'info', '4': 'info' };
      return map[status] || 'info';
    },
    deviceStatusLabel(status) {
      const map = { '0': '正常', '1': '预警', '2': '逾期', '3': '维护', '4': '报废' };
      return map[status] || '未知';
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        labId: null,
        labName: null,
        leader: null,
        phone: null,
        email: null,
        status: "0",
        remark: null
      };
      this.resetForm("form");
    },
    /** 搜索按钮操作 */
    handleQuery() {
      this.queryParams.pageNum = 1;
      this.getList();
    },
    /** 重置按钮操作 */
    resetQuery() {
      this.resetForm("queryForm");
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.labId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加实验室";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const labId = row.labId || this.ids;
      getLab(labId).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改实验室";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.labId != null) {
            updateLab(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addLab(this.form).then(response => {
              this.$modal.msgSuccess("新增成功");
              this.open = false;
              this.getList();
            });
          }
        }
      });
    },
    /** 删除按钮操作 */
    handleDelete(row) {
      const labIds = row.labId || this.ids;
      this.$modal.confirm('是否确认删除实验室编号为"' + labIds + '"的数据项？').then(function() {
        return delLab(labIds);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {});
    },
    /** 导出按钮操作 */
    handleExport() {
      this.download('equipment/lab/export', {
        ...this.queryParams
      }, `lab_${new Date().getTime()}.xlsx`)
    }
  }
};
</script>

<style lang="scss" scoped>
.mb20 { margin-bottom: 20px; }

/* 响应式工具栏 */
.toolbar-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap; // 允许在极端窄屏下换行

  .left-btns {
    display: flex;
    flex-wrap: wrap;
    gap: 5px; // 按钮之间的微小间距
  }

  .right-toggle {
    display: flex;
    align-items: center;
    margin-left: auto; // 确保靠右对齐

    .mode-toggle {
      margin-right: 15px;
    }
  }
}

/* 移动端适配 */
@media (max-width: 768px) {
  .hidden-xs {
    display: none;
  }
  
  .toolbar-row {
    .right-toggle {
      .mode-toggle {
        margin-right: 5px;
      }
    }
  }
}

.lab-card {
  border-radius: 8px;
  border: none;
  transition: all 0.3s;
  overflow: hidden;

  &:hover {
    transform: translateY(-5px);
    box-shadow: 0 10px 25px rgba(0,0,0,0.1) !important;
  }

  .card-header {
    padding: 15px 20px;
    background: linear-gradient(135deg, #f5f7fa 0%, #c3cfe2 100%);
    display: flex;
    justify-content: space-between;
    align-items: center;

    .header-left {
      display: flex;
      align-items: center;
      i { font-size: 18px; color: #409eff; margin-right: 8px; }
      .lab-name { font-weight: bold; font-size: 16px; color: #303133; }
    }
  }

  .card-body {
    padding: 20px;

    .info-row {
      margin-bottom: 12px;
      font-size: 14px;
      .label { color: #909399; margin-right: 10px; }
      .value { color: #606266; font-weight: 500; }
    }

    .asset-stats {
      margin-top: 20px;
      padding: 15px;
      background: #fdf6ec;
      border-radius: 6px;
      display: flex;
      justify-content: space-between;
      align-items: center;
      cursor: pointer;
      transition: background 0.2s;

      &:hover { background: #faecd8; }

      .stat-item {
        .stat-num { font-size: 24px; font-weight: bold; color: #e6a23c; margin-right: 5px; }
        .stat-label { font-size: 13px; color: #8c939d; }
      }
      i { color: #e6a23c; font-size: 18px; }
    }
  }

  .card-footer {
    padding: 10px 15px;
    border-top: 1px dashed #ebeef5;
    background: #fafafa;
    display: flex;
    justify-content: space-around;
    align-items: center;
  }
}
</style>

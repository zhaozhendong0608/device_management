<template>
  <div class="app-container">
    <el-row :gutter="20">
      <!-- 实验室导航树 -->
      <el-col :span="4" :xs="24">
        <div class="head-container">
          <el-input
            v-model="labName"
            placeholder="请输入实验室名称"
            clearable
            size="small"
            prefix-icon="el-icon-search"
            style="margin-bottom: 20px"
          />
        </div>
        <div class="head-container tree-box">
          <el-tree
            :data="labOptions"
            :props="defaultProps"
            :expand-on-click-node="false"
            :filter-node-method="filterNode"
            ref="tree"
            node-key="labId"
            default-expand-all
            highlight-current
            @node-click="handleNodeClick"
          >
            <span class="custom-tree-node" slot-scope="{ node, data }">
              <span><i :class="data.labId === 0 ? 'el-icon-collection' : 'el-icon-office-building'"></i> {{ node.label }}</span>
            </span>
          </el-tree>
        </div>
      </el-col>
      
      <!-- 设备列表区 -->
      <el-col :span="20" :xs="24">
        <el-form :model="queryParams" ref="queryForm" size="small" :inline="true" v-show="showSearch" label-width="68px">
          <el-form-item label="设备名称" prop="deviceName">
            <el-input
              v-model="queryParams.deviceName"
              placeholder="请输入设备名称"
              clearable
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item label="院内编号" prop="deviceSn">
            <el-input
              v-model="queryParams.deviceSn"
              placeholder="请输入院内编号"
              clearable
              @keyup.enter.native="handleQuery"
            />
          </el-form-item>
          <el-form-item label="状态" prop="status">
            <el-select v-model="queryParams.status" placeholder="设备状态" clearable>
              <el-option label="正常" value="0" />
              <el-option label="预警" value="1" />
              <el-option label="逾期" value="2" />
              <el-option label="维修" value="3" />
              <el-option label="报废" value="4" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" icon="el-icon-search" size="mini" @click="handleQuery">搜索</el-button>
            <el-button icon="el-icon-refresh" size="mini" @click="resetQuery">重置</el-button>
          </el-form-item>
        </el-form>

        <el-row :gutter="10" class="mb8">
          <el-col :span="1.5">
            <el-button
              type="primary"
              plain
              icon="el-icon-plus"
              size="mini"
              @click="handleAdd"
              v-hasPermi="['equipment:device:add']"
            >新增</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="success"
              plain
              icon="el-icon-edit"
              size="mini"
              :disabled="single"
              @click="handleUpdate"
              v-hasPermi="['equipment:device:edit']"
            >修改</el-button>
          </el-col>
          <el-col :span="1.5">
            <el-button
              type="danger"
              plain
              icon="el-icon-delete"
              size="mini"
              :disabled="multiple"
              @click="handleDelete"
              v-hasPermi="['equipment:device:remove']"
            >删除</el-button>
          </el-col>
          <right-toolbar :showSearch.sync="showSearch" @queryTable="getList"></right-toolbar>
        </el-row>

        <el-table v-loading="loading" :data="deviceList" @selection-change="handleSelectionChange">
          <el-table-column type="selection" width="55" align="center" />
          <el-table-column label="编号" align="center" prop="deviceSn" />
          <el-table-column label="设备名称" align="center" prop="deviceName" />
          <el-table-column label="型号" align="center" prop="deviceModel" />
          <el-table-column label="分类" align="center" prop="deviceType" />
          <el-table-column label="归属实验室" align="center" prop="labName">
            <template slot-scope="scope">
              <el-tag size="small" effect="plain">{{ scope.row.labName }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="下次检定" align="center" prop="nextInspectDate" width="120">
            <template slot-scope="scope">
              <span>{{ parseTime(scope.row.nextInspectDate, '{y}-{m}-{d}') }}</span>
            </template>
          </el-table-column>
          <el-table-column label="距离检定" align="center" width="100">
            <template slot-scope="scope">
              <span :style="getCountdownStyle(scope.row.nextInspectDate)">
                {{ getCountdown(scope.row.nextInspectDate) }}
              </span>
            </template>
          </el-table-column>
          <el-table-column label="状态" align="center" prop="status">
            <template slot-scope="scope">
              <el-tag :type="statusFormat(scope.row.status)">
                {{ statusLabel(scope.row.status) }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" align="center" class-name="small-padding fixed-width">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="text"
                icon="el-icon-edit"
                @click="handleUpdate(scope.row)"
                v-hasPermi="['equipment:device:edit']"
              >修改</el-button>
              <el-button
                size="mini"
                type="text"
                icon="el-icon-check"
                @click="handleInspect(scope.row)"
                v-hasPermi="['equipment:record:add']"
              >检查</el-button>
              <el-button
                size="mini"
                type="text"
                icon="el-icon-delete"
                @click="handleDelete(scope.row)"
                v-hasPermi="['equipment:device:remove']"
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
      </el-col>
    </el-row>

    <!-- 添加或修改设备对话框 -->
    <el-dialog :title="title" :visible.sync="open" width="650px" append-to-body>
      <el-form ref="form" :model="form" :rules="rules" label-width="100px">
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="设备名称" prop="deviceName">
              <el-input v-model="form.deviceName" placeholder="请输入设备名称" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备型号" prop="deviceModel">
              <el-input v-model="form.deviceModel" placeholder="请输入设备型号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="院内编号" prop="deviceSn">
              <el-input v-model="form.deviceSn" placeholder="请输入院内编号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="出厂编号" prop="factorySn">
              <el-input v-model="form.factorySn" placeholder="请输入出厂编号" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="设备分类" prop="deviceType">
              <el-input v-model="form.deviceType" placeholder="请输入设备分类" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="归属实验室" prop="labId">
              <el-select v-model="form.labId" placeholder="请选择实验室" clearable style="width: 100%">
                <el-option
                  v-for="item in labOptions"
                  :key="item.labId"
                  :label="item.labName"
                  :value="item.labId"
                />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="检定周期" prop="inspectCycle">
              <el-input-number v-model="form.inspectCycle" :min="1" :max="120" controls-position="right" style="width: 120px;" />
              <span style="margin-left: 10px; color: #606266;">个月</span>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="设备状态" prop="status">
              <el-radio-group v-model="form.status" style="white-space: nowrap;">
                <el-radio label="0" style="margin-right: 10px;">正常</el-radio>
                <el-radio label="3" style="margin-right: 10px;">维修</el-radio>
                <el-radio label="4">报废</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="form.remark" type="textarea" :rows="3" placeholder="请输入备注内容" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitForm">确 定</el-button>
        <el-button @click="cancel">取 消</el-button>
      </div>
    </el-dialog>

    <!-- 录入检定记录对话框 -->
    <el-dialog :inspectTitle="inspectTitle" :visible.sync="inspectOpen" width="550px" append-to-body>
      <el-form ref="inspectForm" :model="inspectForm" :rules="inspectRules" label-width="110px">
        <el-form-item label="设备名称">
          <el-input v-model="inspectForm.deviceName" disabled />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="检定日期" prop="inspectDate">
              <el-date-picker clearable
                v-model="inspectForm.inspectDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择检定日期"
                style="width: 100%"
                @change="handleInspectDateChange"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="下次检定日期" prop="nextInspectDate">
              <el-date-picker clearable
                v-model="inspectForm.nextInspectDate"
                type="date"
                value-format="yyyy-MM-dd"
                placeholder="请选择下次检定日期"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="检定单位" prop="inspectOrg">
          <el-input v-model="inspectForm.inspectOrg" placeholder="请输入检定单位" />
        </el-form-item>
        <el-form-item label="检定结果" prop="inspectResult">
          <el-radio-group v-model="inspectForm.inspectResult">
            <el-radio label="0">合格</el-radio>
            <el-radio label="1">不合格</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="证书文件">
          <file-upload v-model="inspectForm.certificateFile" :limit="1" :file-type='["pdf", "jpg", "jpeg", "png", "docx"]' />
        </el-form-item>
        <el-form-item label="备注" prop="remark">
          <el-input v-model="inspectForm.remark" type="textarea" placeholder="请输入备注内容" />
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="submitInspectForm">保 存</el-button>
        <el-button @click="inspectOpen = false">取 消</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import { listDevice, getDevice, delDevice, addDevice, updateDevice } from "@/api/equipment/device";
import { listLab } from "@/api/equipment/lab";
import { addRecord } from "@/api/equipment/record";

export default {
  name: "Device",
  data() {
    return {
      // 遮罩层
      loading: true,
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
      // 设备台账表格数据
      deviceList: [],
      // 弹出层标题
      title: "",
      // 是否显示弹出层
      open: false,
      // 实验室名称 (Search Tree)
      labName: undefined,
      // 实验室树选项
      labOptions: undefined,
      defaultProps: {
        children: "children",
        label: "labName"
      },
      // 查询参数
      queryParams: {
        pageNum: 1,
        pageSize: 10,
        deviceName: null,
        deviceSn: null,
        status: null,
        labId: null,
      },
      // 表单参数
      form: {},
      // 表单校验
      rules: {
        deviceName: [
          { required: true, message: "设备名称不能为空", trigger: "blur" }
        ],
        deviceSn: [
          { required: true, message: "院内编号不能为空", trigger: "blur" }
        ],
        labId: [
          { required: true, message: "归属实验室不能为空", trigger: "change" }
        ]
      },
      // 检定记录弹出层标题
      inspectTitle: "",
      // 是否显示检定记录弹出层
      inspectOpen: false,
      // 检定记录表单参数
      inspectForm: {},
      // 检定记录校验
      inspectRules: {
        inspectDate: [
          { required: true, message: "检定日期不能为空", trigger: "blur" }
        ],
        inspectOrg: [
          { required: true, message: "检定单位不能为空", trigger: "blur" }
        ],
        inspectResult: [
          { required: true, message: "检定结果不能为空", trigger: "change" }
        ]
      }
    };
  },
  watch: {
    // 筛选实验室树
    labName(val) {
      this.$refs.tree.filter(val);
    }
  },
  created() {
    this.getList();
    this.getLabTree();
    
    // 如果是从实验室卡片过来的，获取初始 labId
    const queryLabId = this.$route.query.labId;
    if (queryLabId) {
      this.queryParams.labId = parseInt(queryLabId);
    }
  },
  methods: {
    /** 查询设备台账列表 */
    getList() {
      this.loading = true;
      listDevice(this.queryParams).then(response => {
        this.deviceList = response.rows;
        this.total = response.total;
        this.loading = false;
      });
    },
    // 状态样式格式化
    statusFormat(status) {
      const map = { '0': 'success', '1': 'warning', '2': 'danger', '3': 'info', '4': 'info' };
      return map[status] || 'info';
    },
    // 状态标签格式化
    statusLabel(status) {
      const map = { '0': '正常', '1': '预警', '2': '逾期', '3': '维护', '4': '报废' };
      return map[status] || '未知';
    },
    /** 查询实验室树结构 */
    getLabTree() {
      listLab().then(response => {
        const rootNode = { labId: 0, labName: '全部实验室', children: [] };
        this.labOptions = [rootNode, ...response.rows];
        
        // 初始选中处理
        this.$nextTick(() => {
          if (this.queryParams.labId) {
            this.$refs.tree.setCurrentKey(this.queryParams.labId);
          } else {
            this.$refs.tree.setCurrentKey(0);
          }
        });
      });
    },
    // 筛选节点
    filterNode(value, data) {
      if (!value) return true;
      return data.labName.indexOf(value) !== -1;
    },
    // 节点单击事件
    handleNodeClick(data) {
      this.queryParams.labId = data.labId === 0 ? null : data.labId;
      this.handleQuery();
    },
    // 取消按钮
    cancel() {
      this.open = false;
      this.reset();
    },
    // 表单重置
    reset() {
      this.form = {
        deviceId: null,
        deviceName: null,
        deviceModel: null,
        deviceSn: null,
        factorySn: null,
        deviceType: null,
        labId: this.queryParams.labId, // 默认带出当前选中的实验室
        inspectCycle: 12,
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
      this.queryParams.labId = null;
      this.$refs.tree.setCurrentKey(0);
      this.handleQuery();
    },
    // 多选框选中数据
    handleSelectionChange(selection) {
      this.ids = selection.map(item => item.deviceId);
      this.single = selection.length !== 1;
      this.multiple = !selection.length;
    },
    /** 新增按钮操作 */
    handleAdd() {
      this.reset();
      this.open = true;
      this.title = "添加设备台账";
    },
    /** 修改按钮操作 */
    handleUpdate(row) {
      this.reset();
      const deviceId = row.deviceId || this.ids;
      getDevice(deviceId).then(response => {
        this.form = response.data;
        this.open = true;
        this.title = "修改设备台账";
      });
    },
    /** 提交按钮 */
    submitForm() {
      this.$refs["form"].validate(valid => {
        if (valid) {
          if (this.form.deviceId != null) {
            updateDevice(this.form).then(response => {
              this.$modal.msgSuccess("修改成功");
              this.open = false;
              this.getList();
            });
          } else {
            addDevice(this.form).then(response => {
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
      const deviceIds = row.deviceId || this.ids;
      this.$modal.confirm('是否确认删除设备编号为"' + deviceIds + '"的数据项？').then(function() {
        return delDevice(deviceIds);
      }).then(() => {
        this.getList();
        this.$modal.msgSuccess("删除成功");
      }).catch(() => {});
    },
    /** 检查按钮操作 */
    handleInspect(row) {
      this.inspectForm = {
        deviceId: row.deviceId,
        deviceName: row.deviceName,
        inspectCycle: row.inspectCycle,
        inspectDate: this.parseTime(new Date(), '{y}-{m}-{d}'),
        inspectOrg: null,
        inspectResult: "0",
        certificateFile: null,
        remark: null
      };
      this.handleInspectDateChange(this.inspectForm.inspectDate);
      this.inspectOpen = true;
      this.inspectTitle = "录入检定记录";
    },
    /** 检定日期变更，自动推算下次检定日期 */
    handleInspectDateChange(val) {
      if (val && this.inspectForm.inspectCycle) {
        let date = new Date(val);
        date.setMonth(date.getMonth() + this.inspectForm.inspectCycle);
        this.inspectForm.nextInspectDate = this.parseTime(date, '{y}-{m}-{d}');
      }
    },
    /** 提交检定记录按钮 */
    submitInspectForm() {
      this.$refs["inspectForm"].validate(valid => {
        if (valid) {
          addRecord(this.inspectForm).then(response => {
            this.$modal.msgSuccess("录入成功，设备状态已同步");
            this.inspectOpen = false;
            this.getList();
          });
        }
      });
    },
    /** 计算倒计时文字 */
    getCountdown(nextDate) {
      if (!nextDate) return "-";
      const diff = new Date(nextDate).getTime() - new Date().setHours(0, 0, 0, 0);
      const days = Math.ceil(diff / (1000 * 60 * 60 * 24));
      if (days < 0) return "已逾期";
      if (days === 0) return "今日到期";
      return days + " 天";
    },
    /** 计算倒计时样式 */
    getCountdownStyle(nextDate) {
      if (!nextDate) return "";
      const diff = new Date(nextDate).getTime() - new Date().setHours(0, 0, 0, 0);
      const days = Math.ceil(diff / (1000 * 60 * 60 * 24));
      if (days < 0) return "color: #F56C6C; font-weight: bold;";
      if (days <= 30) return "color: #E6A23C; font-weight: bold;";
      return "color: #67C23A;";
    }
  }
};
</script>

<style lang="scss" scoped>
.head-container {
  padding-bottom: 10px;
}

.tree-box {
  background: #f8f9fa;
  padding: 10px;
  border-radius: 4px;
  min-height: calc(100vh - 200px);
  
  ::v-deep .el-tree {
    background: transparent;
    
    .el-tree-node__content {
      height: 38px;
      border-radius: 4px;
      margin-bottom: 2px;
      
      &:hover {
        background-color: #e8f4ff;
      }
    }
    
    .is-current > .el-tree-node__content {
      background-color: #e8f4ff !important;
      color: #1890ff;
      font-weight: bold;
    }
  }
}

.custom-tree-node {
  font-size: 14px;
  i { margin-right: 5px; }
}
</style>

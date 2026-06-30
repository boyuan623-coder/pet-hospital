<template>
  <div class="app-container">

    <el-tabs v-model="activeTab" @tab-click="handleTabChange">
      <el-tab-pane label="待结算处方" name="prescription"/>
      <el-tab-pane label="账单记录" name="invoice"/>
    </el-tabs>

    <!-- 待结算：已发药未开单 -->
    <div v-show="activeTab === 'prescription'">
      <el-table :data="prescriptionList" border stripe v-loading="loading">
        <el-table-column prop="id" label="处方ID" width="90"/>
        <el-table-column prop="petName" label="宠物"/>
        <el-table-column prop="ownerName" label="主人"/>
        <el-table-column prop="doctorName" label="医生"/>
        <el-table-column prop="totalAmount" label="金额">
          <template slot-scope="scope">￥{{ scope.row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="dispensedAt" label="发药时间" width="170"/>
        <el-table-column label="操作" width="160">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="openPay(scope.row)">
              开单收款
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 账单列表 -->
    <div v-show="activeTab === 'invoice'">
      <el-form :inline="true" size="small" style="margin-bottom:10px">
        <el-form-item label="状态">
          <el-select v-model="invoiceQuery.status" clearable style="width:120px">
            <el-option label="待支付" value="UNPAID"/>
            <el-option label="已支付" value="PAID"/>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadInvoices">查询</el-button>
        </el-form-item>
      </el-form>

      <el-table :data="invoiceList" border stripe v-loading="loading">
        <el-table-column prop="invoiceNo" label="账单号" width="180"/>
        <el-table-column prop="petName" label="宠物"/>
        <el-table-column prop="ownerName" label="主人"/>
        <el-table-column prop="totalAmount" label="金额">
          <template slot-scope="scope">￥{{ scope.row.totalAmount }}</template>
        </el-table-column>
        <el-table-column prop="status" label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 'PAID' ? 'success' : 'warning'">
              {{ scope.row.status === 'PAID' ? '已支付' : '待支付' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="payTime" label="支付时间" width="170"/>
        <el-table-column label="操作" width="200">
          <template slot-scope="scope">
            <el-button size="mini" @click="viewInvoice(scope.row.id)">详情</el-button>
            <el-button
              v-if="scope.row.status === 'UNPAID'"
              size="mini"
              type="primary"
              @click="payExisting(scope.row)"
            >
              收款
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        style="margin-top:15px;text-align:right"
        background
        layout="total, prev, pager, next"
        :total="invoiceTotal"
        :page-size="invoiceQuery.pageSize"
        :current-page="invoiceQuery.pageNum"
        @current-change="changeInvoicePage"
      />
    </div>

    <!-- 收款弹窗 -->
    <el-dialog title="药品收款" :visible.sync="payVisible" width="420px">
      <el-form label-width="90px">
        <el-form-item label="应付金额">
          <span style="font-size:18px;color:#f56c6c">￥{{ payForm.amount }}</span>
        </el-form-item>
        <el-form-item label="支付方式">
          <el-select v-model="payForm.payMethod" placeholder="请选择" style="width:100%">
            <el-option label="现金" value="CASH"/>
            <el-option label="微信" value="WECHAT"/>
            <el-option label="支付宝" value="ALIPAY"/>
            <el-option label="银行卡" value="CARD"/>
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="payVisible = false">取消</el-button>
        <el-button type="primary" @click="confirmPay">确认收款</el-button>
      </div>
    </el-dialog>

    <!-- 账单详情 -->
    <el-dialog title="账单详情" :visible.sync="detailVisible" width="700px">
      <div v-if="invoiceDetail.invoice">
        <p>账单号：{{ invoiceDetail.invoice.invoiceNo }}</p>
        <p>宠物：{{ invoiceDetail.petName }} / 主人：{{ invoiceDetail.ownerName }}</p>
        <p>医生：{{ invoiceDetail.doctorName }}</p>
        <p>金额：￥{{ invoiceDetail.invoice.totalAmount }}</p>
        <el-table :data="invoiceDetail.items" border size="mini" style="margin-top:10px">
          <el-table-column prop="drugName" label="药品"/>
          <el-table-column prop="quantity" label="数量" width="80"/>
          <el-table-column prop="unitPrice" label="单价" width="100"/>
        </el-table>
      </div>
    </el-dialog>

  </div>
</template>

<script>
import { getPrescriptionPage } from '@/api/prescription'
import {
  createInvoiceFromPrescription,
  payInvoice,
  getInvoicePage,
  getInvoiceDetail
} from '@/api/invoice'

export default {
  name: 'NurseInvoice',

  data() {
    return {
      activeTab: 'prescription',
      loading: false,
      prescriptionList: [],
      invoiceList: [],
      invoiceTotal: 0,
      invoiceQuery: {
        status: '',
        pageNum: 1,
        pageSize: 10
      },
      payVisible: false,
      payForm: {
        invoiceId: null,
        amount: 0,
        payMethod: 'CASH'
      },
      detailVisible: false,
      invoiceDetail: {}
    }
  },

  created() {
    this.loadPrescriptions()
  },

  methods: {
    handleTabChange() {
      if (this.activeTab === 'prescription') {
        this.loadPrescriptions()
      } else {
        this.loadInvoices()
      }
    },

    async loadPrescriptions() {
      this.loading = true
      try {
        const res = await getPrescriptionPage({
          status: 'DISPENSED',
          pageNum: 1,
          pageSize: 50
        })
        this.prescriptionList = res.records || []
      } finally {
        this.loading = false
      }
    },

    async loadInvoices() {
      this.loading = true
      try {
        const res = await getInvoicePage(this.invoiceQuery)
        this.invoiceList = res.records || []
        this.invoiceTotal = res.total || 0
      } finally {
        this.loading = false
      }
    },

    changeInvoicePage(page) {
      this.invoiceQuery.pageNum = page
      this.loadInvoices()
    },

    openPay(row) {
      this.payForm = {
        invoiceId: null,
        prescriptionId: row.id,
        amount: row.totalAmount,
        payMethod: 'CASH'
      }
      this.payVisible = true
    },

    payExisting(row) {
      this.payForm = {
        invoiceId: row.id,
        prescriptionId: row.prescriptionId,
        amount: row.totalAmount,
        payMethod: 'CASH'
      }
      this.payVisible = true
    },

    async confirmPay() {
      if (!this.payForm.payMethod) {
        this.$message.warning('请选择支付方式')
        return
      }
      let invoiceId = this.payForm.invoiceId
      if (!invoiceId) {
        const invoice = await createInvoiceFromPrescription(this.payForm.prescriptionId)
        invoiceId = invoice.id
      }
      await payInvoice(invoiceId, { payMethod: this.payForm.payMethod })
      this.$message.success('收款成功')
      this.payVisible = false
      this.loadPrescriptions()
      if (this.activeTab === 'invoice') {
        this.loadInvoices()
      }
    },

    async viewInvoice(id) {
      this.invoiceDetail = await getInvoiceDetail(id)
      this.detailVisible = true
    }
  }
}
</script>

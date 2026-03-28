<template>
  <div class="shipping-address-container">
    <h2 class="page-title">收货地址管理</h2>
    
    <!-- 添加地址按钮 -->
    <el-button type="primary" @click="openAddDialog" class="add-btn">
      <el-icon><Plus /></el-icon> 添加收货地址
    </el-button>
    
    <!-- 地址列表 -->
    <el-card v-if="addresses.length > 0" class="address-list">
      <template v-for="address in addresses" :key="address.id">
        <el-card :body-style="{ padding: '20px' }" class="address-item">
          <div class="address-header">
            <span class="consignee">{{ address.consignee }}</span>
            <span class="phone">{{ address.phone }}</span>
            <el-tag v-if="address.isDefault === 1" size="small" type="success">默认</el-tag>
          </div>
          <div class="address-content">
            {{ address.province }}{{ address.city }}{{ address.district }}{{ address.detailAddress }}
          </div>
          <div class="address-actions">
            <el-button type="primary" size="small" @click="openEditDialog(address)">
              <el-icon><Edit /></el-icon> 编辑
            </el-button>
            <el-button type="danger" size="small" @click="deleteAddress(address.id)">
              <el-icon><Delete /></el-icon> 删除
            </el-button>
            <el-button v-if="address.isDefault !== 1" size="small" @click="setDefault(address.id)">
              <el-icon><Star /></el-icon> 设置默认
            </el-button>
          </div>
        </el-card>
      </template>
    </el-card>
    
    <!-- 空地址提示 -->
    <el-empty v-else description="暂无收货地址" class="empty-address">
      <template #default>
        <el-button type="primary" @click="openAddDialog">添加收货地址</el-button>
      </template>
    </el-empty>
    
    <!-- 添加/编辑地址对话框 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="500px"
      append-to-body
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="100px">
        <el-form-item label="收货人" prop="consignee">
          <el-input v-model="form.consignee" placeholder="请输入收货人姓名" />
        </el-form-item>
        <el-form-item label="联系电话" prop="phone">
          <el-input v-model="form.phone" placeholder="请输入联系电话" />
        </el-form-item>
        <div class="address-selector">
          <el-form-item label="省份" prop="province" class="address-select-item">
            <el-select 
              v-model="form.province" 
              placeholder="请选择省份" 
              style="width: 100%" 
              @change="handleProvinceChange"
              class="form-select"
            >
              <el-option v-for="province in provinces" :key="province" :label="province" :value="province" />
            </el-select>
          </el-form-item>
          <el-form-item label="城市" prop="city" class="address-select-item">
            <el-select 
              v-model="form.city" 
              placeholder="请选择城市" 
              style="width: 100%" 
              @change="handleCityChange"
              class="form-select"
            >
              <el-option v-for="city in cities" :key="city" :label="city" :value="city" />
            </el-select>
          </el-form-item>
          <el-form-item label="区县" prop="district" class="address-select-item">
            <el-select 
              v-model="form.district" 
              placeholder="请选择区县" 
              style="width: 100%"
              class="form-select"
            >
              <el-option v-for="district in districts" :key="district" :label="district" :value="district" />
            </el-select>
          </el-form-item>
        </div>
        <el-form-item label="详细地址" prop="detailAddress">
          <el-input
            v-model="form.detailAddress"
            type="textarea"
            placeholder="请输入详细地址"
            :rows="3"
          />
        </el-form-item>
        <el-form-item>
          <el-checkbox v-model="form.isDefault">设为默认地址</el-checkbox>
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">取消</el-button>
          <el-button type="primary" @click="saveAddress">保存</el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Edit, Delete, Star } from '@element-plus/icons-vue'
import { shippingAddressApi } from '@/api/shippingAddress'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const addresses = ref([])
const dialogVisible = ref(false)
const dialogTitle = ref('添加收货地址')
const form = ref({
  id: null,
  userId: userStore.user?.id,
  consignee: '',
  phone: '',
  province: '',
  city: '',
  district: '',
  detailAddress: '',
  isDefault: 0
})
const formRef = ref(null)

// 表单验证规则
const rules = {
  consignee: [{ required: true, message: '请输入收货人姓名', trigger: 'blur' }],
  phone: [{ required: true, message: '请输入联系电话', trigger: 'blur' }],
  province: [{ required: true, message: '请选择省份', trigger: 'blur' }],
  city: [{ required: true, message: '请选择城市', trigger: 'blur' }],
  district: [{ required: true, message: '请选择区县', trigger: 'blur' }],
  detailAddress: [{ required: true, message: '请输入详细地址', trigger: 'blur' }]
}

// 省份、城市、区县数据
const provinces = ref(['北京市', '上海市', '广东省', '江苏省', '浙江省', '四川省', '山东省', '河南省', '湖北省', '福建省', '湖南省', '河北省', '安徽省', '辽宁省', '黑龙江省', '吉林省', '陕西省', '山西省', '江西省', '广西壮族自治区', '云南省', '贵州省', '甘肃省', '内蒙古自治区', '宁夏回族自治区', '新疆维吾尔自治区', '西藏自治区', '青海省', '海南省', '重庆市', '天津市'])
const cities = ref([])
const districts = ref([])

// 城市数据映射
const cityMap = {
  '北京市': ['北京市'],
  '上海市': ['上海市'],
  '广东省': ['广州市', '深圳市', '东莞市', '佛山市', '珠海市', '汕头市', '韶关市', '湛江市', '肇庆市', '江门市', '茂名市', '惠州市', '梅州市', '汕尾市', '河源市', '阳江市', '清远市', '东莞市', '中山市', '潮州市', '揭阳市', '云浮市'],
  '江苏省': ['南京市', '苏州市', '无锡市', '常州市', '南通市', '连云港市', '淮安市', '盐城市', '扬州市', '镇江市', '泰州市', '宿迁市'],
  '浙江省': ['杭州市', '宁波市', '温州市', '嘉兴市', '湖州市', '绍兴市', '金华市', '衢州市', '舟山市', '台州市', '丽水市'],
  '四川省': ['成都市', '绵阳市', '德阳市', '自贡市', '泸州市', '内江市', '乐山市', '眉山市', '南充市', '宜宾市', '广安市', '达州市', '巴中市', '雅安市', '阿坝藏族羌族自治州', '甘孜藏族自治州', '凉山彝族自治州'],
  '山东省': ['济南市', '青岛市', '淄博市', '枣庄市', '东营市', '烟台市', '潍坊市', '济宁市', '泰安市', '威海市', '日照市', '临沂市', '德州市', '聊城市', '滨州市', '菏泽市'],
  '河南省': ['郑州市', '开封市', '洛阳市', '平顶山市', '安阳市', '鹤壁市', '新乡市', '焦作市', '濮阳市', '许昌市', '漯河市', '三门峡市', '南阳市', '商丘市', '信阳市', '周口市', '驻马店市'],
  '湖北省': ['武汉市', '黄石市', '十堰市', '宜昌市', '襄阳市', '鄂州市', '荆门市', '孝感市', '荆州市', '黄冈市', '咸宁市', '随州市', '恩施土家族苗族自治州'],
  '福建省': ['福州市', '厦门市', '莆田市', '三明市', '泉州市', '漳州市', '南平市', '龙岩市', '宁德市'],
  '湖南省': ['长沙市', '株洲市', '湘潭市', '衡阳市', '邵阳市', '岳阳市', '常德市', '张家界市', '益阳市', '郴州市', '永州市', '怀化市', '娄底市', '湘西土家族苗族自治州'],
  '河北省': ['石家庄市', '唐山市', '秦皇岛市', '邯郸市', '邢台市', '保定市', '张家口市', '承德市', '沧州市', '廊坊市', '衡水市'],
  '安徽省': ['合肥市', '芜湖市', '蚌埠市', '淮南市', '马鞍山市', '淮北市', '铜陵市', '安庆市', '黄山市', '滁州市', '阜阳市', '宿州市', '巢湖市', '六安市', '亳州市', '池州市', '宣城市'],
  '辽宁省': ['沈阳市', '大连市', '鞍山市', '抚顺市', '本溪市', '丹东市', '锦州市', '营口市', '阜新市', '辽阳市', '盘锦市', '铁岭市', '朝阳市', '葫芦岛市'],
  '黑龙江省': ['哈尔滨市', '齐齐哈尔市', '鸡西市', '鹤岗市', '双鸭山市', '大庆市', '伊春市', '佳木斯市', '七台河市', '牡丹江市', '黑河市', '绥化市', '大兴安岭地区'],
  '吉林省': ['长春市', '吉林市', '四平市', '辽源市', '通化市', '白山市', '松原市', '白城市', '延边朝鲜族自治州'],
  '陕西省': ['西安市', '铜川市', '宝鸡市', '咸阳市', '渭南市', '延安市', '汉中市', '榆林市', '安康市', '商洛市'],
  '山西省': ['太原市', '大同市', '阳泉市', '长治市', '晋城市', '朔州市', '晋中市', '运城市', '忻州市', '临汾市', '吕梁市'],
  '江西省': ['南昌市', '景德镇市', '萍乡市', '九江市', '新余市', '鹰潭市', '赣州市', '宜春市', '上饶市', '吉安市', '抚州市'],
  '广西壮族自治区': ['南宁市', '柳州市', '桂林市', '梧州市', '北海市', '防城港市', '钦州市', '贵港市', '玉林市', '百色市', '贺州市', '河池市', '来宾市', '崇左市'],
  '云南省': ['昆明市', '曲靖市', '玉溪市', '保山市', '昭通市', '丽江市', '普洱市', '临沧市', '楚雄彝族自治州', '红河哈尼族彝族自治州', '文山壮族苗族自治州', '西双版纳傣族自治州', '大理白族自治州', '德宏傣族景颇族自治州', '怒江傈僳族自治州', '迪庆藏族自治州'],
  '贵州省': ['贵阳市', '六盘水市', '遵义市', '安顺市', '铜仁市', '毕节市', '黔西南布依族苗族自治州', '黔东南苗族侗族自治州', '黔南布依族苗族自治州'],
  '甘肃省': ['兰州市', '嘉峪关市', '金昌市', '白银市', '天水市', '武威市', '张掖市', '平凉市', '酒泉市', '庆阳市', '定西市', '陇南市', '临夏回族自治州', '甘南藏族自治州'],
  '内蒙古自治区': ['呼和浩特市', '包头市', '乌海市', '赤峰市', '通辽市', '鄂尔多斯市', '呼伦贝尔市', '巴彦淖尔市', '乌兰察布市', '兴安盟', '锡林郭勒盟', '阿拉善盟'],
  '宁夏回族自治区': ['银川市', '石嘴山市', '吴忠市', '固原市', '中卫市'],
  '新疆维吾尔自治区': ['乌鲁木齐市', '克拉玛依市', '吐鲁番市', '哈密市', '昌吉回族自治州', '博尔塔拉蒙古自治州', '巴音郭楞蒙古自治州', '阿克苏地区', '克孜勒苏柯尔克孜自治州', '喀什地区', '和田地区', '伊犁哈萨克自治州', '塔城地区', '阿勒泰地区'],
  '西藏自治区': ['拉萨市', '日喀则市', '昌都市', '林芝市', '山南市', '那曲市', '阿里地区'],
  '青海省': ['西宁市', '海东市', '海北藏族自治州', '黄南藏族自治州', '海南藏族自治州', '果洛藏族自治州', '玉树藏族自治州', '海西蒙古族藏族自治州'],
  '海南省': ['海口市', '三亚市', '三沙市', '儋州市', '五指山市', '文昌市', '琼海市', '万宁市', '东方市', '定安县', '屯昌县', '澄迈县', '临高县', '白沙黎族自治县', '昌江黎族自治县', '乐东黎族自治县', '陵水黎族自治县', '保亭黎族苗族自治县', '琼中黎族苗族自治县'],
  '重庆市': ['重庆市'],
  '天津市': ['天津市']
}

// 区县数据映射
const districtMap = {
  '北京市': ['东城区', '西城区', '朝阳区', '海淀区', '丰台区', '石景山区', '门头沟区', '房山区', '通州区', '顺义区', '昌平区', '大兴区', '怀柔区', '平谷区', '密云区', '延庆区'],
  '上海市': ['黄浦区', '徐汇区', '长宁区', '静安区', '普陀区', '虹口区', '杨浦区', '浦东新区', '闵行区', '宝山区', '嘉定区', '金山区', '松江区', '青浦区', '奉贤区', '崇明区'],
  '广州市': ['越秀区', '海珠区', '荔湾区', '天河区', '白云区', '黄埔区', '番禺区', '花都区', '南沙区', '从化区', '增城区'],
  '深圳市': ['罗湖区', '福田区', '南山区', '宝安区', '龙岗区', '盐田区', '龙华区', '坪山区', '光明区', '大鹏新区'],
  '成都市': ['锦江区', '青羊区', '金牛区', '武侯区', '成华区', '龙泉驿区', '青白江区', '新都区', '温江区', '双流区', '郫都区', '新津区', '都江堰市', '彭州市', '邛崃市', '崇州市', '简阳市', '金堂县', '大邑县', '蒲江县'],
  '杭州市': ['上城区', '下城区', '江干区', '拱墅区', '西湖区', '滨江区', '萧山区', '余杭区', '富阳区', '临安区', '建德市', '桐庐县', '淳安县'],
  '南京市': ['玄武区', '秦淮区', '建邺区', '鼓楼区', '浦口区', '栖霞区', '雨花台区', '江宁区', '六合区', '溧水区', '高淳区'],
  '武汉市': ['江岸区', '江汉区', '硚口区', '汉阳区', '武昌区', '青山区', '洪山区', '东西湖区', '汉南区', '蔡甸区', '江夏区', '黄陂区', '新洲区'],
  '重庆市': ['万州区', '涪陵区', '渝中区', '大渡口区', '江北区', '沙坪坝区', '九龙坡区', '南岸区', '北碚区', '綦江区', '大足区', '渝北区', '巴南区', '黔江区', '长寿区', '江津区', '合川区', '永川区', '南川区', '璧山区', '铜梁区', '潼南区', '荣昌区', '开州区', '梁平区', '武隆区', '城口县', '丰都县', '垫江县', '忠县', '云阳县', '奉节县', '巫山县', '巫溪县', '石柱土家族自治县', '秀山土家族苗族自治县', '酉阳土家族苗族自治县', '彭水苗族土家族自治县'],
  '天津市': ['和平区', '河东区', '河西区', '南开区', '河北区', '红桥区', '东丽区', '西青区', '津南区', '北辰区', '武清区', '宝坻区', '滨海新区', '宁河区', '静海区', '蓟州区']
}

// 为没有区县数据的城市提供默认区县
const getDefaultDistricts = (city) => {
  return [`${city}市区`, `${city}郊区`]
}

// 处理省份变化
const handleProvinceChange = (province) => {
  form.value.city = ''
  form.value.district = ''
  cities.value = cityMap[province] || []
  districts.value = []
}

// 处理城市变化
const handleCityChange = (city) => {
  form.value.district = ''
  districts.value = districtMap[city] || getDefaultDistricts(city)
}

// 获取用户收货地址列表
const getAddresses = async () => {
  try {
    const response = await shippingAddressApi.getByUserId(userStore.user?.id)
    if (response.code === 200) {
      addresses.value = response.data
    }
  } catch (error) {
    console.error('获取收货地址失败:', error)
    ElMessage.error('获取收货地址失败')
  }
}

// 打开添加地址对话框
const openAddDialog = () => {
  form.value = {
    id: null,
    userId: userStore.user?.id,
    consignee: '',
    phone: '',
    province: '',
    city: '',
    district: '',
    detailAddress: '',
    isDefault: 0
  }
  dialogTitle.value = '添加收货地址'
  dialogVisible.value = true
}

// 打开编辑地址对话框
const openEditDialog = (address) => {
  form.value = {
    ...address,
    userId: userStore.user?.id
  }
  dialogTitle.value = '编辑收货地址'
  
  // 初始化城市和区县列表
  if (address.province) {
    cities.value = cityMap[address.province] || []
    if (address.city) {
      districts.value = districtMap[address.city] || getDefaultDistricts(address.city)
    } else {
      districts.value = []
    }
  } else {
    cities.value = []
    districts.value = []
  }
  
  dialogVisible.value = true
}

// 保存地址
const saveAddress = async () => {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (valid) {
      try {
        let response
        if (form.value.id) {
          // 更新地址
          response = await shippingAddressApi.update(form.value)
        } else {
          // 添加地址
          response = await shippingAddressApi.add(form.value)
        }
        
        if (response.code === 200) {
          ElMessage.success(form.value.id ? '更新成功' : '添加成功')
          dialogVisible.value = false
          getAddresses()
        }
      } catch (error) {
        console.error('保存地址失败:', error)
        ElMessage.error('保存地址失败')
      }
    }
  })
}

// 删除地址
const deleteAddress = async (id) => {
  try {
    const response = await shippingAddressApi.delete(id)
    if (response.code === 200) {
      ElMessage.success('删除成功')
      getAddresses()
    }
  } catch (error) {
    console.error('删除地址失败:', error)
    ElMessage.error('删除地址失败')
  }
}

// 设置默认地址
const setDefault = async (id) => {
  try {
    const response = await shippingAddressApi.setDefault(id, userStore.user?.id)
    if (response.code === 200) {
      ElMessage.success('设置默认地址成功')
      getAddresses()
    }
  } catch (error) {
    console.error('设置默认地址失败:', error)
    ElMessage.error('设置默认地址失败')
  }
}

// 页面加载时获取地址列表
onMounted(() => {
  getAddresses()
})
</script>

<style scoped>
.shipping-address-container {
  padding: 20px;
}

.page-title {
  font-size: 24px;
  font-weight: bold;
  margin-bottom: 20px;
  color: #333;
}

.add-btn {
  margin-bottom: 20px;
}

.address-list {
  margin-top: 20px;
}

.address-item {
  margin-bottom: 20px;
  border: 1px solid #e4e7ed;
  border-radius: 4px;
  transition: all 0.3s;
}

.address-item:hover {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.address-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
}

.consignee {
  font-weight: bold;
  margin-right: 20px;
}

.phone {
  margin-right: 20px;
}

.address-content {
  margin-bottom: 15px;
  color: #666;
  line-height: 1.5;
}

.address-actions {
  display: flex;
  gap: 10px;
}

.empty-address {
  margin-top: 50px;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.form-input,
.form-select,
.form-textarea {
  width: 100%;
  transition: all 0.3s ease;
}

.form-input:hover,
.form-select:hover,
.form-textarea:hover {
  box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.2);
}

.form-textarea {
  resize: vertical;
}

.address-selector {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  margin-bottom: 15px;
}

.address-select-item {
  flex: 1;
  min-width: 150px;
  margin-bottom: 0 !important;
}

.default-address-checkbox {
  margin-top: 10px;
  margin-bottom: 15px;
}

.cancel-button {
  margin-right: 10px;
  transition: all 0.3s ease;
}

.save-button {
  transition: all 0.3s ease;
}

.save-button:hover {
  transform: translateY(-1px);
  box-shadow: 0 2px 12px 0 rgba(64, 158, 255, 0.5);
}

.cancel-button:hover {
  transform: translateY(-1px);
}
</style>
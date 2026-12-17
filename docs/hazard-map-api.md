# 台风危险性图接口

前端先按台风 ID 查询地图范围，再将图片作为地图图层加载。接口只读取事先生成的结果，请求不会启动计算。

## 查询危险性图

GET /typhoon/{typhoonId}/hazard-map?resolutionM=1000

| 参数 | 必填 | 说明 |
| --- | --- | --- |
| typhoonId | 是 | 台风列表的 id，1 至 36 位字母、数字、下划线或连字符 |
| resolutionM | 否 | 生成时使用的正整数分辨率，单位为米，默认 1000 |

成功返回 HTTP 200，响应示例中的坐标和 ID 仅用于说明。

```json
{
  "code": 200,
  "msg": "操作成功",
  "data": {
    "typhoonId": "storm-1",
    "resolutionM": 1000,
    "crs": "EPSG:4326",
    "bounds": [109.5, 20.1, 117.3, 25.6],
    "imageUrl": "hazard-map/image?resolutionM=1000"
  }
}
```

bounds 的顺序为西、南、东、北，经纬度单位为度。图片已从原始 GeoTIFF 的投影坐标系重投影到 WGS84，图中无数据区域为透明。imageUrl 相对于本次元数据请求的完整 URL 解析，保留服务的上下文路径和查询分辨率。

## 获取图片

GET /typhoon/{typhoonId}/hazard-map/image?resolutionM=1000

成功返回 HTTP 200 和 image/png 二进制数据，响应设置 Cache-Control: no-store。两个请求的 resolutionM 应一致。生成结果被替换后重新查询元数据并更新图片。

两个接口在 ID 或分辨率无效时返回 HTTP 400，指定结果不存在时返回 HTTP 404，读取失败时返回 HTTP 500。错误响应不保证带 JSON 正文。服务经过网关时，请确保两条路径均被转发，跨域访问时按部署环境配置 CORS 和图片访问权限。

## Mapbox GL JS 示例

示例假设地图已初始化，apiBase 是服务根地址，结尾包含 /。切换台风时先移除旧图层和数据源，避免继续显示旧图。

```js
async function showHazardMap(map, apiBase, typhoonId, resolutionM = 1000) {
  const layerId = 'typhoon-hazard-layer'
  const sourceId = 'typhoon-hazard-image'
  if (map.getLayer(layerId)) map.removeLayer(layerId)
  if (map.getSource(sourceId)) map.removeSource(sourceId)

  const metadataUrl = new URL(
    'typhoon/' + encodeURIComponent(typhoonId) + '/hazard-map?resolutionM=' + resolutionM,
    apiBase
  )
  const response = await fetch(metadataUrl)
  if (response.status === 404) return false
  if (!response.ok) throw new Error('危险图查询失败，HTTP ' + response.status)
  const result = await response.json()
  if (result.code !== 200) throw new Error(result.msg || '危险图查询失败')

  const { bounds, imageUrl } = result.data
  const [west, south, east, north] = bounds
  map.addSource(sourceId, {
    type: 'image',
    url: new URL(imageUrl, metadataUrl).href,
    coordinates: [[west, north], [east, north], [east, south], [west, south]]
  })
  map.addLayer({
    id: layerId,
    type: 'raster',
    source: sourceId,
    paint: { 'raster-opacity': 0.75, 'raster-fade-duration': 0 }
  })
  return true
}
```

实际交互应在切换台风时取消或忽略之前未完成的请求，避免旧响应覆盖新选择。image 数据源由地图组件单独加载，如果接口需要认证，应配置地图组件的请求转换或代理，使图片请求也携带所需凭证。

## 手动生成和部署

从项目根目录运行，启动 Python GeoTIFF 服务后传入一个或多个台风 ID。

```bash
./gradlew :module-example:generateHazardMaps --args='台风ID1 台风ID2 台风ID3'
```

通过 `HAZARD_RESOLUTION_M` 指定生成分辨率，单位为米。例如，按 500 米分辨率生成：

```bash
HAZARD_RESOLUTION_M=500 \
./gradlew :module-example:generateHazardMaps --args='台风ID1 台风ID2 台风ID3'
```

每个 ID 依次调用 Python 服务并单独处理，失败不会阻止后续 ID。只要有失败，命令最终以非零状态退出并在日志中列出失败项。ID 格式在调用前整体校验。重新生成同一个 ID 和分辨率时，成功后原子替换旧结果，失败时保留旧结果。

可用环境变量设置 Python 地址、分辨率和输出目录。

```bash
HAZARD_PYTHON_BASE_URL=http://127.0.0.1:8000 \
HAZARD_RESOLUTION_M=1000 \
HAZARD_OUTPUT_DIR=/data/typhoon-hazard \
./gradlew :module-example:generateHazardMaps --args='台风ID1 台风ID2'
```

示例占位符请替换为真实 ID。Python 服务默认为 http://127.0.0.1:8000，分辨率默认为 1000 米。输出目录默认为执行 Gradle 时的项目根目录下 hazard-map-output/。Java API 使用同一个 HAZARD_OUTPUT_DIR 环境变量，或通过 Spring 配置 hazard.output-dir 指定目录。服务从其他工作目录启动时，建议两端均使用相同的绝对路径，确保服务进程有读取权限、生成进程有写入权限。多实例部署时需要共享目录或将结果分发至各实例。

生成结果以每个台风和分辨率对应的 ZIP 保存，其中包含 PNG 和范围元数据，接口不需要访问 Python 服务的文件目录。生成时使用的分级为 [0, 0.2)、[0.2, 0.4)、[0.4, 0.6)、[0.6, 0.8)、[0.8, +∞)，颜色分别为 #2ca25f、#7fcdbb、#fdae61、#f46d43、#d73027，NoData 值 -9999 和未分级像元透明。

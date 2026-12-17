# 危险图 GeoTIFF 手动测试

测试方法位于：

```text
modules/module-example/src/test/java/org/lemon/model/example/HazardGeoTiffGenerationTest.java
```

它会执行以下步骤：

1. 调用 Python 的 `POST /api/typhoons/{typhoon_id}/hazard-geotiff`。
2. 保存 Python 返回的原始 GeoTIFF。
3. 使用 `common-gis` 的 GeoTools 方法读取单波段 GeoTIFF。
4. 按危险性指数区间生成透明 PNG。

默认输出目录是：

```text
modules/module-example/build/hazard-map-output/
```

## 运行方式

启动 Python 服务后，使用真实的 `typhoon_list.id` 运行：

```bash
./gradlew :module-example:test \
  --tests org.lemon.model.example.HazardGeoTiffGenerationTest \
  --rerun-tasks \
  -Dhazard.typhoon-id=01a26b21-19a4-79df-8809-06696e5a3919
```

自定义 Python 地址、像元分辨率和输出目录：

```bash
./gradlew :module-example:test \
  --tests org.lemon.model.example.HazardGeoTiffGenerationTest \
  --rerun-tasks \
  -Dhazard.typhoon-id=01a26b21-19a4-79df-8809-06696e5a3919 \
  -Dhazard.python-base-url=http://127.0.0.1:8000 \
  -Dhazard.resolution-m=1000 \
  -Dhazard.output-dir=/tmp/typhoon-hazard
```

也可以使用环境变量：

```bash
HAZARD_TYPHOON_ID=01a26b21-19a4-79df-8809-06696e5a3919 \
HAZARD_PYTHON_BASE_URL=http://127.0.0.1:8000 \
./gradlew :module-example:test \
  --tests org.lemon.model.example.HazardGeoTiffGenerationTest
```

没有提供台风 ID 时，测试会自动跳过，避免普通测试任务依赖 Python 服务。

默认颜色分级如下：

| 归一化值 | 颜色 |
|---:|---|
| 0.0 至 0.2 | `#2ca25f` |
| 0.2 至 0.4 | `#7fcdbb` |
| 0.4 至 0.6 | `#fdae61` |
| 0.6 至 0.8 | `#f46d43` |
| 0.8 至 1.0 | `#d73027` |

如果需要调整颜色或分级，修改测试类中的 `DEFAULT_CLASSES`。

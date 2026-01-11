package com.sq.propsid.sakura.rumahsultan.sq_libs.network

import com.google.gson.annotations.SerializedName

data class SQPropsDataResponse(

	@field:SerializedName("data_items")
	val propsItems: List<PropsItemsItem?>? = null
)

data class PropsItemsItem(

	@field:SerializedName("data_title")
	val propsTitle: String? = null,

	@field:SerializedName("data_id")
	val propsId: List<String?>? = null,

	@field:SerializedName("data_image")
	val propsImage: String? = null
)

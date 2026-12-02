/*
 * This file is part of OneConfig.
 * OneConfig - Next Generation Config Library for Minecraft: Java Edition
 * Copyright (C) 2021~2026 Polyfrost.
 *   <https://polyfrost.org> <https://github.com/Polyfrost/>
 *
 * DO NOT ALTER OR REMOVE COPYRIGHT NOTICES OR THIS FILE HEADER.
 *
 *   OneConfig is licensed under the terms of version 3 of the GNU Lesser
 * General Public License as published by the Free Software Foundation, AND
 * under the Additional Terms Applicable to OneConfig, as published by Polyfrost,
 * either version 1.0 of the Additional Terms, or (at your option) any later
 * version.
 *
 *   This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE. See the GNU
 * Lesser General Public License for more details.
 *
 *   You should have received a copy of the GNU Lesser General Public
 * License.  If not, see <https://www.gnu.org/licenses/>. You should
 * have also received a copy of the Additional Terms Applicable
 * to OneConfig, as published by Polyfrost. If not, see
 * <https://polyfrost.org/legal/oneconfig/additional-terms>
 */

package org.goonclient.goonconfig.api.config.v1.serialize.adapter.impl;

import org.goonclient.compose.render.GoonColor;
import org.goonclient.goonconfig.api.config.v1.serialize.adapter.Adapter;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GoonColorAdapter extends Adapter<GoonColor, Object> {
	@Override
	public Object serialize(GoonColor in) {
		if (!in.getChroma() && !in.getGradientEnabled()) {
			return rgba(in.getRawArgb());
		}

		Map<String, Object> out = new HashMap<>();
		out.put("rgba", rgba(in.getRawArgb()));
		if (in.getChroma()) {
			out.put("chroma", true);
			out.put("chromaSpeed", in.getChromaSpeed());
		}
		if (in.getGradientEnabled()) {
			out.put("gradient", rgba(in.getGradientArgb()));
		}
		return out;
	}

	@Override
	public GoonColor deserialize(Object in) {
		if (in instanceof Map<?, ?>) {
			Map<?, ?> map = (Map<?, ?>) in;
			GoonColor color = deserialize(map.get("rgba"));
			Object speed = map.get("chromaSpeed");
			GoonColor out = color.withChroma(
				Boolean.TRUE.equals(map.get("chroma")),
				speed instanceof Number ? ((Number) speed).floatValue() : color.getChromaSpeed()
			);
			Object gradient = map.get("gradient");
			if (gradient != null) {
				out = out.withGradient(true, deserialize(gradient).getRawArgb());
			}
			return out;
		}
		if (in instanceof int[]) {
			int[] color = (int[]) in;
			return GoonColor.Companion.rgba(color[0], color[1], color[2], color[3]);
		}
		if (in instanceof List<?>) {
			List<?> color = (List<?>) in;
			return GoonColor.Companion.rgba(
				((Number) color.get(0)).intValue(),
				((Number) color.get(1)).intValue(),
				((Number) color.get(2)).intValue(),
				((Number) color.get(3)).intValue()
			);
		}
		if (in instanceof Number) {
			int argb = (int) ((Number) in).longValue();
			return GoonColor.Companion.rgba((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, (argb >> 24) & 0xFF);
		}
		if (in instanceof String) {
			return GoonColor.Companion.hex((String) in);
		}
		throw new IllegalArgumentException("Unsupported GoonColor value: " + in);
	}

	@Override
	public Class<GoonColor> getTargetClass() {
		return GoonColor.class;
	}

	@Override
	public Class<Object> getOutputClass() {
		return Object.class;
	}

	private static int[] rgba(int argb) {
		return new int[]{
			(argb >> 16) & 0xFF,
			(argb >> 8) & 0xFF,
			argb & 0xFF,
			(argb >> 24) & 0xFF
		};
	}
}

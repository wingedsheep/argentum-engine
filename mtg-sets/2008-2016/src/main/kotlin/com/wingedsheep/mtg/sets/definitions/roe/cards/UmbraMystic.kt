package com.wingedsheep.mtg.sets.definitions.roe.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

/**
 * Umbra Mystic
 * {2}{W}
 * Creature — Human Wizard
 * 2/2
 *
 * Auras attached to permanents you control have umbra armor.
 *
 * The group is the Auras themselves — umbra armor lives on the Aura — scoped by their host's
 * controller, not their own: an opponent's Aura on your creature gains it, your Aura on an
 * opponent's creature doesn't. The host's control is read through projection, so the grant follows
 * a stolen host.
 */
val UmbraMystic = card("Umbra Mystic") {
    manaCost = "{2}{W}"
    colorIdentity = "W"
    typeLine = "Creature — Human Wizard"
    power = 2
    toughness = 2
    oracleText = "Auras attached to permanents you control have umbra armor. (If an enchanted permanent " +
        "you control would be destroyed, instead remove all damage from it and destroy an Aura attached to it.)"

    staticAbility {
        ability = GrantKeyword(
            Keyword.UMBRA_ARMOR,
            GroupFilter(
                GameObjectFilter.Enchantment.withSubtype("Aura")
                    .attachedTo(GameObjectFilter.Permanent.youControl())
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "52"
        artist = "Matt Stewart"
        imageUri = "https://cards.scryfall.io/normal/front/a/5/a55705d3-8640-478e-ace4-f4f900d617c5.jpg?1783942000"
    }
}

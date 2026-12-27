package com.wingedsheep.mtg.sets.definitions.dst.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter


/**
 * Shield of Kaldra
 * {4}
 * Legendary Artifact — Equipment
 * Equipment named Sword of Kaldra, Shield of Kaldra, and Helm of Kaldra have indestructible.
 * Equipped creature has indestructible. (Damage and effects that say "destroy" don't destroy it.)
 * Equip {4}
 */
val ShieldOfKaldra = card("Shield of Kaldra") {
    manaCost = "{4}"
    colorIdentity = ""
    typeLine = "Legendary Artifact — Equipment"
    oracleText = "Equipment named Sword of Kaldra, Shield of Kaldra, and Helm of Kaldra have indestructible.\nEquipped creature has indestructible. (Damage and effects that say \"destroy\" don't destroy it.)\nEquip {4}"
    staticAbility {
        val gear = GameObjectFilter.Artifact.withSubtype("Equipment")
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter(
            gear.named("Sword of Kaldra") or gear.named("Shield of Kaldra") or gear.named("Helm of Kaldra")
        ))
    }
    staticAbility {
        ability = GrantKeyword(Keyword.INDESTRUCTIBLE, GroupFilter.attachedCreature())
    }
    equipAbility("{4}")
    metadata {
        rarity = Rarity.RARE
        collectorNumber = "139"
        artist = "Donato Giancola"
        imageUri = "https://cards.scryfall.io/normal/front/d/3/d3e09c8a-6c55-491b-96e9-6cf05f673ac3.jpg"
    }
}

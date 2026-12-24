package com.wingedsheep.mtg.sets.definitions.dsc.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val SoaringLightbringer = card("Soaring Lightbringer") {
    manaCost = "{4}{W}"
    colorIdentity = "W"
    typeLine = "Enchantment Creature — Bird Glimmer"
    power = 4
    toughness = 5
    oracleText = "Flying\n" +
        "Other enchantment creatures you control have flying.\n" +
        "Whenever you attack a player, create a 1/1 white Glimmer enchantment creature token that's tapped " +
        "and attacking that player."

    keywords(Keyword.FLYING)

    staticAbility {
        ability = GrantKeyword(Keyword.FLYING, GroupFilter(GameObjectFilter.Creature.youControl() and GameObjectFilter.Enchantment, excludeSelf = true))
    }

    triggeredAbility {
        trigger = Triggers.you.attacksAPlayer()
        effect = Effects.CreateToken(
            power = 1, toughness = 1, count = 1,
            creatureTypes = setOf("Glimmer"),
            colors = setOf(Color.WHITE),
            enchantmentToken = true, tapped = true, attacking = true,
            attackedPlayer = EffectTarget.PlayerRef(Player.TriggeringPlayer),
            imageUri = "https://cards.scryfall.io/normal/front/4/7/475c7449-2c95-4873-94de-68a5e06cdfb8.jpg?1783909267"
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "11"
        artist = "Michele Giorgi"
        flavorText = "Hope arrives on silent wings."
        imageUri = "https://cards.scryfall.io/normal/front/f/c/fc7895bf-a5fe-45bd-bc57-c4abe0703900.jpg?1783909663"
        ruling("2024-09-20", "Soaring Lightbringer's last ability will trigger once for each player you attack.")
    }
}

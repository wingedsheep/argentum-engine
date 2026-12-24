package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.effects.WardCost
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter

val HraesvelgrOfTheFirstBrood = card("Hraesvelgr of the First Brood") {
    manaCost = "{4}{U}"
    colorIdentity = "U"
    typeLine = "Legendary Creature — Elder Dragon"
    power = 5
    toughness = 5
    oracleText = "Flying, vigilance, ward {2}\n" +
        "Shiva's Aid — When Hraesvelgr enters and whenever you cast a noncreature spell, target creature " +
        "gets +1/+0 until end of turn and can't be blocked this turn."

    keywords(Keyword.FLYING, Keyword.VIGILANCE)

    keywordAbility(KeywordAbility.Ward(WardCost.Mana("{2}")))

    triggeredAbility {
        trigger = Triggers.or(Triggers.self.enters(), Triggers.you.casts(GameObjectFilter.Noncreature))
        val t = target(TargetFilter.Creature)
        effect = Effects.ModifyStats(1, 0, t) then
            Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "37"
        artist = "Néstor Ossandón Leal"
        flavorText = "\"Never shall our grief be assuaged nor our loss forgotten.\""
        imageUri = "https://cards.scryfall.io/normal/front/a/b/abcfefe3-c66d-4512-bcc3-c9a39cfbb983.jpg?1783906362"
        ruling("2025-06-06", "Hraesvelgr's last ability resolves before the spell that caused it to trigger. It resolves even if that spell is countered or otherwise leaves the stack.")
        ruling("2025-06-06", "Once a creature has been blocked, Hraesvelgr's last ability won't cause it to become unblocked.")
    }
}

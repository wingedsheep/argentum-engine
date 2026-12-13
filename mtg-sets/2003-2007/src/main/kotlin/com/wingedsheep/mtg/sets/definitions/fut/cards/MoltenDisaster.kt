package com.wingedsheep.mtg.sets.definitions.fut.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.DynamicAmounts
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.KeywordAbility
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Molten Disaster — Future Sight #102
 * {X}{R}{R} · Sorcery
 *
 * Kicker {R}
 * If this spell was kicked, it has split second.
 * Molten Disaster deals X damage to each creature without flying and each player.
 *
 * The middle ability is a self-scoped [GrantKeyword] gated on the kick; the engine's split-second
 * lock reads it off the spell on the stack. The damage is Earthquake's.
 */
val MoltenDisaster = card("Molten Disaster") {
    manaCost = "{X}{R}{R}"
    colorIdentity = "R"
    typeLine = "Sorcery"
    oracleText = "Kicker {R} (You may pay an additional {R} as you cast this spell.)\n" +
        "If this spell was kicked, it has split second. (As long as this spell is on the stack, players " +
        "can't cast spells or activate abilities that aren't mana abilities.)\n" +
        "Molten Disaster deals X damage to each creature without flying and each player."

    keywordAbility(KeywordAbility.kicker("{R}"))

    staticAbility {
        condition = Conditions.WasKicked
        ability = GrantKeyword(Keyword.SPLIT_SECOND, GroupFilter.source())
    }

    spell {
        effect = Effects.ForEachInGroup(
            GroupFilter.AllCreatures.withoutKeyword(Keyword.FLYING),
            Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.IterationEntity)
        ) then Effects.ForEachPlayer(
            Player.Each,
            listOf(Effects.DealDamage(DynamicAmounts.xValue(), EffectTarget.Controller))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "102"
        artist = "Ittoku"
        imageUri = "https://cards.scryfall.io/normal/front/3/1/31e0713c-dbf4-4403-ae69-58fd483e2481.jpg?1783943106"
        ruling("2007-05-01", "If Molten Disaster was kicked, Molten Disaster has split second as long as it's on the stack.")
        ruling("2024-11-08", "If you copy a kicked spell on the stack, the copy is also kicked. If the copied spell is a permanent spell, the token the copy of that spell becomes when it enters is also kicked.")
    }
}

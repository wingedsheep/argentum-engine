package com.wingedsheep.mtg.sets.definitions.mor.cards

import com.wingedsheep.sdk.core.Color
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.AbilityCost
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.OnEnterRun
import com.wingedsheep.sdk.scripting.TimingRule
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

/**
 * Murmuring Bosk
 * Land — Forest
 *
 * ({T}: Add {G}.)
 * As this land enters, you may reveal a Treefolk card from your hand. If you don't, this land
 * enters tapped.
 * {T}: Add {W} or {B}. This land deals 1 damage to you.
 *
 * The Forest subtype grants the intrinsic {G} ability (as on Sapseep Forest), so only the
 * painland-style {W}/{B} abilities are scripted (Adarkar Wastes' shape). The reveal is Lorwyn's
 * tribal-reveal shape (see Secluded Glen): [GameObjectFilter.Any] with a Treefolk subtype, so
 * Kindred Treefolk cards count.
 */
val MurmuringBosk = card("Murmuring Bosk") {
    typeLine = "Land — Forest"
    colorIdentity = "WBG"
    oracleText = "({T}: Add {G}.)\n" +
        "As this land enters, you may reveal a Treefolk card from your hand. " +
        "If you don't, this land enters tapped.\n" +
        "{T}: Add {W} or {B}. This land deals 1 damage to you."

    replacementEffect(
        OnEnterRun(
            Effects.MayRevealCardFromHand(
                filter = GameObjectFilter.Any.withSubtype("Treefolk"),
                otherwise = Effects.EnterTapped(),
            )
        )
    )

    activatedAbility {
        cost = AbilityCost.Tap
        effect = Effects.AddMana(Color.WHITE) then Effects.DealDamage(1, EffectTarget.PlayerRef(Player.You))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    activatedAbility {
        cost = AbilityCost.Tap
        effect = Effects.AddMana(Color.BLACK) then Effects.DealDamage(1, EffectTarget.PlayerRef(Player.You))
        manaAbility = true
        timing = TimingRule.ManaAbility
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "147"
        artist = "John Avon"
        imageUri = "https://cards.scryfall.io/normal/front/7/d/7d4f8cc7-3d02-4cf2-920f-2cc32b58f397.jpg?1783942774"
    }
}

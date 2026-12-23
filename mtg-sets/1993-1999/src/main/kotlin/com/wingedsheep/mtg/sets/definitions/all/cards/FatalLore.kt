package com.wingedsheep.mtg.sets.definitions.all.cards

import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.effects.Mode
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetObject

val FatalLore = card("Fatal Lore") {
    manaCost = "{2}{B}{B}"
    colorIdentity = "B"
    typeLine = "Sorcery"
    oracleText = "An opponent chooses one —\n" +
        "• You draw three cards.\n" +
        "• You destroy up to two target creatures that player controls. They can't be regenerated. That " +
        "player draws up to three cards."

    spell {
        val opponent = EffectTarget.PlayerRef(Player.ChosenOpponent)
        effect = Effects.Modal(
            modeChooser = Player.ChosenOpponent,
            modes = listOf(
                Mode.noTarget(Effects.DrawCards(3), "The caster draws three cards"),
                Mode.withTarget(
                    effect = Effects.ForEachTarget(
                        Effects.Destroy(EffectTarget.ContextTarget(0), noRegenerate = true)
                    ) then Effects.DrawUpTo(3, opponent),
                    target = TargetObject(
                        filter = TargetFilter.Creature.targetPlayerControls(opponent),
                        count = 2,
                        optional = true
                    ),
                    description = "The caster destroys up to two creatures you control. You draw up to three cards."
                )
            )
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "48"
        artist = "Lawrence Snelly"
        flavorText = "\"All knowledge has its price.\"\n—Gerda Äagesdotter, Archmage of the Unseen"
        imageUri = "https://cards.scryfall.io/normal/front/2/4/24ba0b83-9671-4ee7-996d-57a3616b9c66.jpg?1783947187"
        ruling("2004-10-04", "The opponent chooses which option they want (this is a mode choice). If they choose the “destroy” option, you choose the zero, one, or two targets after that.")
    }
}

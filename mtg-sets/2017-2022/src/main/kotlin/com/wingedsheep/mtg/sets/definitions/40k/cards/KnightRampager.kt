package com.wingedsheep.mtg.sets.definitions.`40k`.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Step
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget
import com.wingedsheep.sdk.scripting.targets.TargetChooser
import com.wingedsheep.sdk.scripting.targets.TargetOpponent

val KnightRampager = card("Knight Rampager") {
    manaCost = "{4}{R}"
    colorIdentity = "R"
    typeLine = "Artifact Creature — Knight"
    power = 6
    toughness = 5
    oracleText = "Trample\n" +
        "Frenzied Rampage — At the beginning of combat on your turn, choose an opponent at random. This " +
        "creature attacks that player this combat if able.\n" +
        "When this creature dies, it deals 4 damage to target opponent chosen at random."

    keywords(Keyword.TRAMPLE)

    triggeredAbility {
        trigger = Triggers.you.beginningOf(Step.BEGIN_COMBAT)
        effect = Effects.ChooseOpponent(random = true) then
            Effects.MarkMustAttackThisCombat(EffectTarget.Self, EffectTarget.PlayerRef(Player.ChosenOpponent))
    }

    triggeredAbility {
        trigger = Triggers.self.dies()
        val t = target(TargetOpponent(chooser = TargetChooser.Random))
        effect = Effects.DealDamage(4, t)
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "80★"
        artist = "Games Workshop"
        imageUri = "https://cards.scryfall.io/normal/front/2/9/2914deed-da95-4f34-9227-0dbaaadd7cba.jpg?1783920887"
        ruling("2022-10-07", "If Knight Rampager has multiple attack requirements applied to it, usually because it was also goaded, you must obey as many of the requirements as possible without violating any restrictions (such as effects that say it \"can't attack\") that might apply. For example, if the player chosen randomly also goaded Knight Rampager, then Knight Rampager must attack, but would be allowed to attack any player.")
        ruling("2022-10-07", "If the spell you cast with the cascade ability is a creature, it will have entered the battlefield this turn when Let the Galaxy Burn resolves and will not take damage from Let the Galaxy Burn's effect.")
    }
}

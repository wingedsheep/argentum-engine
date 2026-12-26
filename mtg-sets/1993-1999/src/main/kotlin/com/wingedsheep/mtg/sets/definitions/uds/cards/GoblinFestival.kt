package com.wingedsheep.mtg.sets.definitions.uds.cards

import com.wingedsheep.sdk.dsl.Costs
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Targets
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val GoblinFestival = card("Goblin Festival") {
    manaCost = "{1}{R}"
    colorIdentity = "R"
    typeLine = "Enchantment"
    oracleText = "{2}: This enchantment deals 1 damage to any target. Flip a coin. If you lose the flip, choose one " +
        "of your opponents. That player gains control of this enchantment."

    activatedAbility {
        cost = Costs.Mana("{2}")
        val t = target(Targets.Any)
        effect = Effects.DealDamage(1, t) then Effects.FlipCoin(
            lostEffect = Effects.ChooseOpponent() then
                Effects.GiveControl(EffectTarget.Self, EffectTarget.PlayerRef(Player.ChosenOpponent))
        )
    }

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "83"
        artist = "Jeff Laubenstein"
        flavorText = "\"What are we celebratin' again?\""
        imageUri = "https://cards.scryfall.io/normal/front/a/c/ac067eb8-427f-4bfa-b392-0bb41ac8370e.jpg?1783946069"
        ruling("2004-10-04", "If you activate this multiple times in a row so the stack has more than one of this ability on it, the abilities will still resolve even if Goblin Festival leaves the battlefield or leaves your control before they resolve. For example, if activate the ability twice, and after the first flip you lose control of it because you lost the toss, or it leaves the battlefield, then you still flip for the second ability.")
        ruling("2004-10-04", "The controller of the ability chooses one of their opponents. If this card changes controllers before the ability resolves, you still pick an opponent of the player who controlled it when it was activated.")
    }
}

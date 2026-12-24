package com.wingedsheep.mtg.sets.definitions.who.cards

import com.wingedsheep.sdk.core.AbilityFlag
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.ExertAsItAttacks
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val ClockworkDroid = card("Clockwork Droid") {
    manaCost = "{2}"
    colorIdentity = ""
    typeLine = "Artifact Creature — Robot"
    power = 3
    toughness = 1
    oracleText = "You may exert this creature as it attacks. When you do, it can't be blocked this turn and you " +
        "scry 1. (An exerted creature won't untap during your next untap step. To scry 1, look at the top " +
        "card of your library. You may put that card on the bottom.)"

    staticAbility {
        ability = ExertAsItAttacks()
    }

    triggeredAbility {
        trigger = Triggers.self.exertedAsItAttacks()
        effect = Effects.GrantKeyword(AbilityFlag.CANT_BE_BLOCKED, EffectTarget.Self) then Effects.Scry(1)
    }

    metadata {
        rarity = Rarity.UNCOMMON
        collectorNumber = "172"
        artist = "Andrey Kuzinskiy"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b4fa6d0-dc2d-4903-bbba-6cf83be2b187.jpg?1783914618"
        ruling("2023-10-13", "You may exert Clockwork Droid only as you attack with it. You can't do so later in combat, and creatures put onto the battlefield attacking can't be exerted. The ability that triggers on exerting it will resolve before blockers are declared.")
        ruling("2023-10-13", "If an exerted creature is already untapped during your next untap step (most likely because it had vigilance or an effect untapped it), exert's effect preventing it from untapping expires without having done anything.")
        ruling("2023-10-13", "You can't exert a creature unless an effect allows you to do so. Similar effects that \"tap and freeze\" a creature don't exert that creature.")
        ruling("2023-10-13", "If you gain control of another player's creature until end of turn and exert it, and then that player regains control of it, it will untap during that player's untap step.")
    }
}

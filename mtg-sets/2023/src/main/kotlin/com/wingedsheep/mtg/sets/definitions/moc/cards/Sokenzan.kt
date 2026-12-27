package com.wingedsheep.mtg.sets.definitions.moc.cards

import com.wingedsheep.sdk.core.Keyword
import com.wingedsheep.sdk.core.Phase
import com.wingedsheep.sdk.dsl.Conditions
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Patterns
import com.wingedsheep.sdk.dsl.VariantTriggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantKeyword
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter

val Sokenzan = card("Sokenzan") {
    colorIdentity = ""
    typeLine = "Plane — Kamigawa"
    oracleText = "All creatures get +1/+1 and have haste.\nWhenever chaos ensues, untap all creatures that attacked this turn. If it's a main phase, there is an additional combat phase after this phase, followed by an additional main phase."

    staticAbility {
        ability = ModifyStats(1, 1, GroupFilter.AllCreatures)
    }

    staticAbility {
        ability = GrantKeyword(Keyword.HASTE, GroupFilter.AllCreatures)
    }

    triggeredAbility {
        trigger = VariantTriggers.chaos()
        effect = Patterns.Group.untapGroup(GroupFilter(GameObjectFilter.Creature.attackedThisTurn())) then Effects.If(
            Conditions.IsInPhase(Phase.PRECOMBAT_MAIN, Phase.POSTCOMBAT_MAIN, yoursOnly = false),
            Effects.AddCombatPhase then Effects.AddMainPhase
        )
    }

    metadata {
        rarity = Rarity.COMMON
        collectorNumber = "157"
        artist = "Brian Snõddy"
        imageUri = "https://cards.scryfall.io/normal/front/a/7/a70f7633-0851-4205-a736-3b11d4823f10.jpg?1783917210"
        ruling("2009-10-01", "If you roll {CHAOS} twice in the same main phase, two new combat phases will be created. However, all creatures that attacked this turn untap as the chaos abilities resolve, not as the combat phases start. Any creature that attacks in the second combat phase will remain tapped during the third combat phase (unless you roll {CHAOS} again).")
        ruling("2009-10-01", "A plane card is treated as if its text box included \"When you roll {PW}, put this card on the bottom of its owner's planar deck face down, then move the top card of your planar deck off that planar deck and turn it face up.\" This is called the \"planeswalking ability.\"")
        ruling("2009-10-01", "The controller of a face-up plane card is the player designated as the \"planar controller.\" Normally, the planar controller is whoever the active player is. However, if the current planar controller would leave the game, instead the next player in turn order that wouldn't leave the game becomes the planar controller, then the old planar controller leaves the game. The new planar controller retains that designation until they leave the game or a different player becomes the active player, whichever comes first.")
        ruling("2009-10-01", "A face-up plane card that's turned face down becomes a new object with no relation to its previous existence. In particular, it loses all counters it may have had.")
        ruling("2009-10-01", "If an ability of a plane refers to \"you,\" it's referring to whoever the plane's controller is at the time, not to the player that started the game with that plane card in their deck. Many abilities of plane cards affect all players, while many others affect only the planar controller, so read each ability carefully.")
    }
}

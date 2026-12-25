package com.wingedsheep.mtg.sets.definitions.fic.cards

import com.wingedsheep.sdk.core.Zone
import com.wingedsheep.sdk.dsl.Effects
import com.wingedsheep.sdk.dsl.Triggers
import com.wingedsheep.sdk.dsl.card
import com.wingedsheep.sdk.dsl.grantedTriggeredAbility
import com.wingedsheep.sdk.dsl.jobSelect
import com.wingedsheep.sdk.model.Rarity
import com.wingedsheep.sdk.scripting.GameObjectFilter
import com.wingedsheep.sdk.scripting.GrantSubtype
import com.wingedsheep.sdk.scripting.GrantTriggeredAbility
import com.wingedsheep.sdk.scripting.ModifyStats
import com.wingedsheep.sdk.scripting.effects.SuccessCriterion
import com.wingedsheep.sdk.scripting.filters.unified.GroupFilter
import com.wingedsheep.sdk.scripting.filters.unified.TargetFilter
import com.wingedsheep.sdk.scripting.references.Player
import com.wingedsheep.sdk.scripting.targets.EffectTarget

val BlueMagesCane = card("Blue Mage's Cane") {
    manaCost = "{2}{U}"
    colorIdentity = "U"
    typeLine = "Artifact — Equipment"
    oracleText = "Job select\n" +
        "Equipped creature gets +0/+2, is a Wizard in addition to its other types, and has \"Whenever this " +
        "creature attacks, exile up to one target instant or sorcery card from defending player's " +
        "graveyard. If you do, copy it. You may cast the copy by paying {3} rather than paying its mana " +
        "cost.\"\n" +
        "Spirit of the Whalaqee — Equip {2}"

    jobSelect()

    staticAbility {
        ability = ModifyStats(0, 2, GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantSubtype("Wizard", GroupFilter.attachedCreature())
    }

    staticAbility {
        ability = GrantTriggeredAbility(
            grantedTriggeredAbility {
                trigger = Triggers.self.attacks()
                val t = target(TargetFilter(GameObjectFilter.InstantOrSorcery.ownedBy(EffectTarget.PlayerRef(Player.DefendingPlayer)), zone = Zone.GRAVEYARD), optional = true)
                effect = Effects.IfYouDo(Effects.Exile(t), Effects.Pipeline {
                        val copy = copyCard(t)
                        run(Effects.May(Effects.CastFromCollectionByPaying(copy, "{3}")))
                    }, successCriterion = SuccessCriterion.Performed(SuccessCriterion.Action.EXILED))
            }
        )
    }

    equipAbility("{2}")

    metadata {
        rarity = Rarity.RARE
        collectorNumber = "35"
        artist = "Eglė Mosakaitė"
        imageUri = "https://cards.scryfall.io/normal/front/9/b/9b3cfc13-db4e-4ec3-8444-f715bcd43be6.jpg?1783906363"
        ruling("2025-06-06", "If you cast a spell by paying {3} rather than paying its mana cost, you can't choose to cast it for any other alternative cost. You can, however, pay additional costs. If the spell has any mandatory additional costs, those must be paid to cast the card.")
        ruling("2025-06-06", "If the Hero token is destroyed, the Equipment stays on the battlefield.")
        ruling("2025-06-06", "If the spell has {X} in its mana cost, you must choose 0 as the value of X when casting it by paying {3} rather than paying its mana cost.")
        ruling("2025-06-06", "If you don't want to cast the copy, you can choose not to; the copy ceases to exist the next time state-based actions are performed.")
        ruling("2025-06-06", "The Hero token enters as a 1/1 creature, then the Equipment becomes attached to it. Abilities that trigger when a creature enters the battlefield see that a 1/1 creature entered the battlefield.")
        ruling("2025-06-06", "If the job select ability causes two Hero tokens to be created (due to an effect such as that of Doubling Season), the Equipment becomes attached to only one of them.")
        ruling("2025-06-06", "You cast the copy while the ability is resolving and still on the stack. You can't wait to cast it later in the turn.")
        ruling("2025-06-06", "You may pay the Equipment's equip cost as normal to move it from the Hero token to another creature you control.")
    }
}
